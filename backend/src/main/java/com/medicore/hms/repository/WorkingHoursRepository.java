package com.medicore.hms.repository;

import com.medicore.hms.entity.WorkingHours;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkingHoursRepository extends JpaRepository<WorkingHours, Long> {
    List<WorkingHours> findByDoctorId(Long doctorId);

    Optional<WorkingHours> findByDoctorIdAndDay(Long doctorId, DayOfWeek day);
}
