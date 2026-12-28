package com.medicore.hms.repository;

import com.medicore.hms.entity.LeaveRequest;
import com.medicore.hms.entity.LeaveStatus;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveRepository extends JpaRepository<LeaveRequest, Long> {
    List<LeaveRequest> findByDoctorIdOrderByStartDateDesc(Long doctorId);

    List<LeaveRequest> findByDoctorIdAndStatusIn(Long doctorId, Collection<LeaveStatus> statuses);

    List<LeaveRequest> findAllByOrderByStartDateDesc();

    long countByStatus(LeaveStatus status);

    boolean existsByDoctorIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long doctorId, LeaveStatus status, LocalDate onOrBefore, LocalDate onOrAfter);
}
