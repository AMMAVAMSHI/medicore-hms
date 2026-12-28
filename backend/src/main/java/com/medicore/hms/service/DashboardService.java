package com.medicore.hms.service;

import com.medicore.hms.dto.Count;
import com.medicore.hms.dto.Dashboard;
import com.medicore.hms.dto.DayCount;
import com.medicore.hms.dto.DoctorCount;
import com.medicore.hms.dto.Totals;
import com.medicore.hms.entity.Appointment;
import com.medicore.hms.entity.AppointmentStatus;
import com.medicore.hms.entity.LeaveStatus;
import com.medicore.hms.entity.Payment;
import com.medicore.hms.entity.PaymentStatus;
import com.medicore.hms.entity.Role;
import com.medicore.hms.repository.AppointmentRepository;
import com.medicore.hms.repository.DoctorRepository;
import com.medicore.hms.repository.LeaveRepository;
import com.medicore.hms.repository.PaymentRepository;
import com.medicore.hms.repository.UserRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** A "visit" is a completed appointment. */
@Service
@Transactional(readOnly = true)
public class DashboardService {
    private final AppointmentRepository appointments;
    private final AppointmentService appointmentService;
    private final PaymentRepository payments;
    private final DoctorRepository doctors;
    private final UserRepository users;
    private final LeaveRepository leaves;
    private final Clock clock;

    public DashboardService(AppointmentRepository appointments, AppointmentService appointmentService,
                               PaymentRepository payments, DoctorRepository doctors, UserRepository users,
                               LeaveRepository leaves, Clock clock) {
        this.appointments = appointments;
        this.appointmentService = appointmentService;
        this.payments = payments;
        this.doctors = doctors;
        this.users = users;
        this.leaves = leaves;
        this.clock = clock;
    }

    public Dashboard dashboard(LocalDate from,
                               LocalDate to) {
        LocalDate end = to != null ? to : LocalDate.now(clock);
        LocalDate start = from != null ? from : end.minusDays(29);
        List<Appointment> inRange = appointments.findByDateBetween(start, end);
        List<Appointment> visits = inRange.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.COMPLETED).toList();

        BigDecimal revenue = inRange.stream()
                .map(a -> payments.findByAppointmentId(a.getId()).orElse(null))
                .filter(p -> p != null && p.getStatus() == PaymentStatus.PAID)
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        var departmentCounts = count(visits, a -> a.getDoctor().getDepartment().getName());
        List<Count> byDepartment = departmentCounts.entrySet().stream()
                .map(e -> new Count(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingLong(Count::visits).reversed())
                .toList();

        var doctorCounts = count(visits, a -> a.getDoctor().getId());
        List<DoctorCount> byDoctor = doctors.findAll().stream()
                .map(d -> new DoctorCount(d.getUser().getName(), d.getDepartment().getName(),
                        doctorCounts.getOrDefault(d.getId(), 0L)))
                .sorted(Comparator.comparingLong(DoctorCount::visits).reversed())
                .toList();

        var dayCounts = count(visits, Appointment::getDate);
        List<DayCount> daily = new ArrayList<>();
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            daily.add(new DayCount(d, dayCounts.getOrDefault(d, 0L)));
        }

        Totals totals = new Totals(inRange.size(), visits.size(),
                status(inRange, AppointmentStatus.BOOKED), status(inRange, AppointmentStatus.CANCELLED),
                revenue, users.countByRole(Role.PATIENT),
                doctors.findAll().stream().filter(d -> d.getUser().isActive()).count(),
                leaves.countByStatus(LeaveStatus.PENDING),
                appointments.findAll().stream().filter(appointmentService::needsReschedule).count());
        return new Dashboard(start, end, totals, byDepartment, byDoctor, daily);
    }

    private static long status(List<Appointment> list, AppointmentStatus status) {
        return list.stream().filter(a -> a.getStatus() == status).count();
    }

    private static <K> java.util.Map<K, Long> count(List<Appointment> list, Function<Appointment, K> key) {
        return list.stream().collect(Collectors.groupingBy(key, Collectors.counting()));
    }
}
