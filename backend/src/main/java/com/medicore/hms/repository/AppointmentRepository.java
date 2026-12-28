package com.medicore.hms.repository;

import com.medicore.hms.entity.Appointment;
import com.medicore.hms.entity.AppointmentStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientIdOrderByDateDescTimeDesc(Long patientId);

    List<Appointment> findByDoctorIdOrderByDateDescTimeDesc(Long doctorId);

    List<Appointment> findByDoctorIdAndDateOrderByTime(Long doctorId, LocalDate date);

    List<Appointment> findAllByOrderByDateDescTimeDesc();

    List<Appointment> findByDateBetween(LocalDate from, LocalDate to);

    List<Appointment> findByDoctorIdAndStatusAndDateGreaterThanEqual(
            Long doctorId, AppointmentStatus status, LocalDate from);

    List<Appointment> findByDoctorIdAndStatusAndDateBetween(
            Long doctorId, AppointmentStatus status, LocalDate from, LocalDate to);

    boolean existsByDoctorIdAndPatientId(Long doctorId, Long patientId);

    boolean existsByPatientSlot(String patientSlot);
}
