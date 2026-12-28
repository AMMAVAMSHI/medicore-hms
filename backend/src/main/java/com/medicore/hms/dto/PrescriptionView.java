package com.medicore.hms.dto;

import com.medicore.hms.entity.Appointment;
import com.medicore.hms.entity.Medicine;
import com.medicore.hms.entity.Prescription;
import java.time.LocalDate;
import java.util.List;

public record PrescriptionView(Long id, Long appointmentId, LocalDate date, String doctorName,
                               String department, String patientName, String diagnosis, String notes,
                               LocalDate followUpDate, List<Medicine> medicines) {
    public static PrescriptionView of(Prescription p) {
        Appointment a = p.getAppointment();
        return new PrescriptionView(p.getId(), a.getId(), a.getDate(), a.getDoctor().getUser().getName(),
                a.getDoctor().getDepartment().getName(), a.getPatient().getName(), p.getDiagnosis(),
                p.getNotes(), p.getFollowUpDate(), List.copyOf(p.getMedicines()));
    }
}
