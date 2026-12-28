package com.medicore.hms.service;

import com.medicore.hms.dto.PrescriptionForm;
import com.medicore.hms.dto.PrescriptionView;
import com.medicore.hms.entity.Appointment;
import com.medicore.hms.entity.AppointmentStatus;
import com.medicore.hms.entity.Prescription;
import com.medicore.hms.exception.ApiException;
import com.medicore.hms.repository.PrescriptionRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PrescriptionService {
    private final NotificationService notes;

    private final PrescriptionRepository prescriptions;
    private final AppointmentService appointments;
    private final Clock clock;

    public PrescriptionService(PrescriptionRepository prescriptions, AppointmentService appointments,
                               Clock clock, NotificationService notes) {
        this.notes = notes;
        this.prescriptions = prescriptions;
        this.appointments = appointments;
        this.clock = clock;
    }

    public List<PrescriptionView> forPatient(Long patientId) {
        return prescriptions.findByAppointmentPatientIdOrderByAppointmentDateDesc(patientId)
                .stream().map(PrescriptionView::of).toList();
    }

    /** History view: any doctor who has seen this patient may read their prescriptions. */
    public List<PrescriptionView> forDoctor(Long userId, Long patientId) {
        appointments.history(userId, patientId); // throws if not their patient
        return forPatient(patientId);
    }

    /** Creates or updates the prescription and completes the visit. */
    public PrescriptionView write(Long userId, Long id, PrescriptionForm form) {
        Appointment a = appointments.ownedByDoctor(userId, id);
        if (a.getStatus() == AppointmentStatus.CANCELLED || a.getStatus() == AppointmentStatus.NO_SHOW) {
            throw ApiException.conflict("This appointment did not take place");
        }
        if (a.getDate().isAfter(LocalDate.now(clock))) {
            throw ApiException.conflict("Prescriptions can be written from the day of the visit");
        }
        Prescription p = prescriptions.findByAppointmentId(id).orElseGet(Prescription::new);
        p.setAppointment(a);
        p.setDiagnosis(form.diagnosis());
        p.setNotes(form.notes());
        p.setFollowUpDate(form.followUpDate());
        p.setMedicines(new ArrayList<>(form.medicines()));
        a.setStatus(AppointmentStatus.COMPLETED);
        notes.send(a.getPatient().getId(), "Your prescription is ready");
        return PrescriptionView.of(prescriptions.save(p));
    }
}
