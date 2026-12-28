package com.medicore.hms.service;

import com.medicore.hms.dto.Balance;
import com.medicore.hms.dto.LeaveView;
import com.medicore.hms.entity.AppointmentStatus;
import com.medicore.hms.entity.Doctor;
import com.medicore.hms.entity.LeaveRequest;
import com.medicore.hms.entity.LeaveStatus;
import com.medicore.hms.exception.ApiException;
import com.medicore.hms.repository.AppointmentRepository;
import com.medicore.hms.repository.DoctorRepository;
import com.medicore.hms.repository.LeaveRepository;
import com.medicore.hms.util.DateRange;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LeaveService {
    private final NotificationService notes;

    private final LeaveRepository leaves;
    private final DoctorRepository doctors;
    private final DoctorService doctorService;
    private final AppointmentRepository appointments;
    private final LeavePolicy policy;
    private final Clock clock;

    public LeaveService(LeaveRepository leaves, DoctorRepository doctors, DoctorService doctorService,
                        AppointmentRepository appointments, LeavePolicy policy, Clock clock, NotificationService notes) {
        this.notes = notes;
        this.leaves = leaves;
        this.doctors = doctors;
        this.doctorService = doctorService;
        this.appointments = appointments;
        this.policy = policy;
        this.clock = clock;
    }

    public LeaveView request(Long userId, LocalDate start, LocalDate end, String reason) {
        Doctor doctor = doctorService.forUser(userId);
        DateRange range = new DateRange(start, end);
        policy.checkRequest(range, LocalDate.now(clock), activeRanges(doctor.getId()));
        LeaveRequest leave = new LeaveRequest();
        leave.setDoctor(doctor);
        leave.setStartDate(start);
        leave.setEndDate(end);
        leave.setReason(reason);
        return view(leaves.save(leave));
    }

    public LeaveView cancel(Long userId, Long leaveId) {
        Doctor doctor = doctorService.forUser(userId);
        LeaveRequest leave = get(leaveId);
        if (!leave.getDoctor().getId().equals(doctor.getId())) {
            throw ApiException.notFound("Leave request");
        }
        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw ApiException.conflict("Only pending requests can be cancelled");
        }
        leave.setStatus(LeaveStatus.CANCELLED);
        return view(leave);
    }

    /** Limits are checked again at approval time because other approvals may have happened since. */
    public LeaveView decide(Long leaveId, boolean approve, String note) {
        LeaveRequest leave = get(leaveId);
        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw ApiException.conflict("This request has already been decided");
        }
        if (approve) {
            checkCanApprove(leave);
        }
        leave.setStatus(approve ? LeaveStatus.APPROVED : LeaveStatus.REJECTED);
        leave.setAdminNote(note);
        notes.send(leave.getDoctor().getUser().getId(),
                "Your leave request was " + (approve ? "approved" : "rejected"));
        return view(leave);
    }

    @Transactional(readOnly = true)
    public List<LeaveView> forDoctor(Long userId) {
        Long id = doctorService.forUser(userId).getId();
        return leaves.findByDoctorIdOrderByStartDateDesc(id).stream().map(this::view).toList();
    }

    @Transactional(readOnly = true)
    public List<LeaveView> all() {
        return leaves.findAllByOrderByStartDateDesc().stream().map(this::view).toList();
    }

    @Transactional(readOnly = true)
    public Balance balance(Long userId) {
        Long id = doctorService.forUser(userId).getId();
        int year = LocalDate.now(clock).getYear();
        long approved = daysIn(id, LeaveStatus.APPROVED, year);
        long pending = daysIn(id, LeaveStatus.PENDING, year);
        return new Balance(year, policy.annualAllowance(), approved, pending,
                Math.max(0, policy.annualAllowance() - approved - pending), policy.maxConsecutiveDays());
    }

    private void checkCanApprove(LeaveRequest leave) {
        Doctor doctor = leave.getDoctor();
        if (leave.getEndDate().isBefore(LocalDate.now(clock))) {
            throw ApiException.conflict("These dates have already passed");
        }
        List<DateRange> ownApproved = leaves
                .findByDoctorIdAndStatusIn(doctor.getId(), List.of(LeaveStatus.APPROVED))
                .stream().map(LeaveRequest::range).toList();
        // The original start date may be past by now, so validate from that date.
        LocalDate today = LocalDate.now(clock);
        policy.checkRequest(leave.range(),
                leave.getStartDate().isBefore(today) ? leave.getStartDate() : today, ownApproved);

        List<List<DateRange>> colleagues = doctors.findByDepartmentId(doctor.getDepartment().getId())
                .stream()
                .filter(d -> !d.getId().equals(doctor.getId()))
                .map(d -> leaves.findByDoctorIdAndStatusIn(d.getId(), List.of(LeaveStatus.APPROVED))
                        .stream().map(LeaveRequest::range).toList())
                .toList();
        policy.checkDepartmentCover(leave.range(), colleagues);
    }

    private List<DateRange> activeRanges(Long doctorId) {
        return leaves.findByDoctorIdAndStatusIn(doctorId, List.of(LeaveStatus.PENDING, LeaveStatus.APPROVED))
                .stream().map(LeaveRequest::range).toList();
    }

    private long daysIn(Long doctorId, LeaveStatus status, int year) {
        return leaves.findByDoctorIdAndStatusIn(doctorId, List.of(status)).stream()
                .mapToLong(l -> l.range().daysInYear(year)).sum();
    }

    private LeaveRequest get(Long id) {
        return leaves.findById(id).orElseThrow(() -> ApiException.notFound("Leave request"));
    }

    private LeaveView view(LeaveRequest l) {
        Doctor d = l.getDoctor();
        long affected = appointments
                .findByDoctorIdAndStatusAndDateBetween(d.getId(), AppointmentStatus.BOOKED,
                        l.getStartDate(), l.getEndDate())
                .size();
        return new LeaveView(l.getId(), d.getId(), d.getUser().getName(), d.getDepartment().getName(),
                l.getStartDate(), l.getEndDate(), l.range().days(), l.getReason(), l.getStatus(),
                l.getAdminNote(), affected);
    }
}
