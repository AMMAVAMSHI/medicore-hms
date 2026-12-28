package com.medicore.hms.repository;

import com.medicore.hms.entity.Prescription;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    Optional<Prescription> findByAppointmentId(Long appointmentId);

    boolean existsByAppointmentId(Long appointmentId);

    List<Prescription> findByAppointmentPatientIdOrderByAppointmentDateDesc(Long patientId);
}
