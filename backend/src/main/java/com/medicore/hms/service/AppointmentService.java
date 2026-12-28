package com.medicore.hms.service;

import com.medicore.hms.dto.AppointmentView;
import com.medicore.hms.entity.Appointment;
import com.medicore.hms.entity.AppointmentStatus;
import com.medicore.hms.entity.Doctor;
import com.medicore.hms.entity.LeaveStatus;
import com.medicore.hms.entity.Payment;
import com.medicore.hms.entity.Treatment;
import com.medicore.hms.exception.ApiException;
import com.medicore.hms.repository.AppointmentRepository;
import com.medicore.hms.repository.LeaveRepository;
import com.medicore.hms.repository.PaymentRepository;
import com.medicore.hms.repository.PrescriptionRepository;
import com.medicore.hms.repository.TreatmentRepository;
import com.medicore.hms.repository.UserRepository;
import com.medicore.hms.repository.WorkingHoursRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AppointmentService {
    private final NotificationService notes;

    private static final int BOOKING_WINDOW_DAYS = 90;

    private final AppointmentRepository appointments;
    private final DoctorService doctors;
    private final WorkingHoursRepository hours;
    private final LeaveRepository leaves;
    private final TreatmentRepository treatments;
    private final UserRepository users;
    private final PaymentRepository payments;
    private final PrescriptionRepository prescriptions;
    private final Clock clock;

    public AppointmentService(AppointmentRepository appointments, DoctorService doctors,
                              WorkingHoursRepository hours, LeaveRepository leaves,
                              TreatmentRepository treatments, UserRepository users,
                              PaymentRepository payments, PrescriptionRepository prescriptions, Clock clock, NotificationService notes) {
        this.notes = notes;
        this.appointments = appointments;
        this.doctors = doctors;
        this.hours = hours;
        this.leaves = leaves;
        this.treatments = treatments;
        this.users = users;
        this.payments = payments;
        this.prescriptions = prescriptions;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<LocalTime> freeSlots(Long doctorId, LocalDate date) {
        Doctor doctor = doctors.get(doctorId);
        LocalDate today = LocalDate.now(clock);
        if (!doctor.getUser().isActive() || date.isBefore(today)
                || date.isAfter(today.plusDays(BOOKING_WINDOW_DAYS)) || onLeave(doctorId, date)) {
            return List.of();
        }
        Set<LocalTime> taken = appointments.findByDoctorIdAndDateOrderByTime(doctorId, date).stream()
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
                .map(Appointment::getTime)
                .collect(Collectors.toSet());
        return hours.findByDoctorIdAndDay(doctorId, date.getDayOfWeek())
                .map(h -> SlotPlanner.freeSlots(date, h.getStart(), h.getEnd(), taken,
                        LocalDateTime.now(clock)))
                .orElse(List.of());
    }

    public AppointmentView book(Long patientId, Long doctorId, LocalDate date, LocalTime time,
                                Long treatmentId, String reason) {
        Doctor doctor = doctors.get(doctorId);
        Treatment treatment = null;
        if (treatmentId != null) {
            treatment = treatments.findById(treatmentId)
                    .orElseThrow(() -> ApiException.notFound("Treatment"));
            if (!treatment.getDepartment().getId().equals(doctor.getDepartment().getId())) {
                throw ApiException.conflict("That treatment is not offered by this doctor's department");
            }
        }
        requireFree(doctorId, date, time);
        requirePatientFree(patientId, date, time);

        Appointment appointment = new Appointment();
        appointment.setPatient(users.findById(patientId).orElseThrow(() -> ApiException.notFound("Patient")));
        appointment.setDoctor(doctor);
        appointment.setTreatment(treatment);
        appointment.setReason(reason);
        appointment.schedule(date, time);
        appointments.saveAndFlush(appointment);

        BigDecimal amount = treatment == null ? doctor.getFee() : treatment.getPrice();
        payments.save(new Payment(appointment, amount));
        tell(appointment, "Appointment booked");
        return view(appointment);
    }

    public AppointmentView cancelByPatient(Long patientId, Long appointmentId) {
        Appointment a = get(appointmentId);
        if (!a.getPatient().getId().equals(patientId)) {
            throw ApiException.notFound("Appointment");
        }
        requireBooked(a);
        if (!a.getDate().atTime(a.getTime()).isAfter(LocalDateTime.now(clock))) {
            throw ApiException.conflict("Past appointments cannot be cancelled");
        }
        return cancel(a, "Cancelled by patient");
    }

    public AppointmentView cancelByAdmin(Long appointmentId, String note) {
        Appointment a = get(appointmentId);
        requireBooked(a);
        return cancel(a, note == null || note.isBlank() ? "Cancelled by hospital" : note);
    }

    public AppointmentView reschedule(Long appointmentId, LocalDate date, LocalTime time, String note) {
        Appointment a = get(appointmentId);
        requireBooked(a);
        requireFree(a.getDoctor().getId(), date, time);
        requirePatientFree(a.getPatient().getId(), date, time);
        a.schedule(date, time);
        a.setNote(note == null || note.isBlank() ? "Rescheduled by hospital" : note);
        appointments.flush();
        tell(a, "Appointment rescheduled");
        return view(a);
    }

    public AppointmentView markNoShow(Long userId, Long appointmentId) {
        Appointment a = ownedByDoctor(userId, appointmentId);
        requireBooked(a);
        if (a.getDate().atTime(a.getTime()).isAfter(LocalDateTime.now(clock))) {
            throw ApiException.conflict("This appointment has not started yet");
        }
        a.setStatus(AppointmentStatus.NO_SHOW);
        return view(a);
    }

    @Transactional(readOnly = true)
    public List<AppointmentView> forPatient(Long patientId) {
        return views(appointments.findByPatientIdOrderByDateDescTimeDesc(patientId));
    }

    @Transactional(readOnly = true)
    public List<AppointmentView> forDoctor(Long userId, LocalDate date) {
        Long doctorId = doctors.forUser(userId).getId();
        return views(date == null
                ? appointments.findByDoctorIdOrderByDateDescTimeDesc(doctorId)
                : appointments.findByDoctorIdAndDateOrderByTime(doctorId, date));
    }

    /** A doctor may read a patient's history only if they have an appointment together. */
    @Transactional(readOnly = true)
    public List<AppointmentView> history(Long userId, Long patientId) {
        Long doctorId = doctors.forUser(userId).getId();
        if (!appointments.existsByDoctorIdAndPatientId(doctorId, patientId)) {
            throw ApiException.forbidden("This is not one of your patients");
        }
        return views(appointments.findByPatientIdOrderByDateDescTimeDesc(patientId));
    }

    @Transactional(readOnly = true)
    public List<AppointmentView> all() {
        return views(appointments.findAllByOrderByDateDescTimeDesc());
    }

    public Appointment ownedByDoctor(Long userId, Long appointmentId) {
        Appointment a = get(appointmentId);
        if (!a.getDoctor().getId().equals(doctors.forUser(userId).getId())) {
            throw ApiException.notFound("Appointment");
        }
        return a;
    }

    /** Booked, but the doctor is now on approved leave or deactivated. */
    public boolean needsReschedule(Appointment a) {
        return a.getStatus() == AppointmentStatus.BOOKED
                && !a.getDate().isBefore(LocalDate.now(clock))
                && (!a.getDoctor().getUser().isActive() || onLeave(a.getDoctor().getId(), a.getDate()));
    }

    private AppointmentView cancel(Appointment a, String note) {
        a.cancel(note);
        payments.findByAppointmentId(a.getId()).ifPresent(Payment::void_);
        tell(a, "Appointment cancelled");
        return view(a);
    }

    private void tell(Appointment a, String event) {
        String when = " on " + a.getDate() + " at " + a.getTime();
        notes.send(a.getPatient().getId(), event + " with " + a.getDoctor().getUser().getName() + when);
        notes.send(a.getDoctor().getUser().getId(), event + " for " + a.getPatient().getName() + when);
    }

    private boolean onLeave(Long doctorId, LocalDate date) {
        return leaves.existsByDoctorIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                doctorId, LeaveStatus.APPROVED, date, date);
    }

    private void requireFree(Long doctorId, LocalDate date, LocalTime time) {
        if (!freeSlots(doctorId, date).contains(time)) {
            throw ApiException.conflict("That time slot is not available");
        }
    }

    private void requirePatientFree(Long patientId, LocalDate date, LocalTime time) {
        if (appointments.existsByPatientSlot(patientId + "|" + date + "|" + time)) {
            throw ApiException.conflict("The patient already has an appointment at that time");
        }
    }

    private static void requireBooked(Appointment a) {
        if (a.getStatus() != AppointmentStatus.BOOKED) {
            throw ApiException.conflict("Only booked appointments can be changed");
        }
    }

    private Appointment get(Long id) {
        return appointments.findById(id).orElseThrow(() -> ApiException.notFound("Appointment"));
    }

    private List<AppointmentView> views(List<Appointment> list) {
        return list.stream().map(this::view).toList();
    }

    private AppointmentView view(Appointment a) {
        Doctor d = a.getDoctor();
        Payment p = payments.findByAppointmentId(a.getId()).orElse(null);
        return new AppointmentView(a.getId(), a.getDate(), a.getTime(), a.getStatus(), a.getReason(),
                a.getNote(), a.getPatient().getId(), a.getPatient().getName(), d.getId(),
                d.getUser().getName(), d.getDepartment().getName(),
                a.getTreatment() == null ? "Consultation" : a.getTreatment().getName(),
                p == null ? null : p.getId(), p == null ? null : p.getAmount(),
                p == null ? null : p.getStatus(),
                prescriptions.existsByAppointmentId(a.getId()), needsReschedule(a));
    }
}
