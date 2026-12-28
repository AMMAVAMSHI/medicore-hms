package com.medicore.hms.controller;

import com.medicore.hms.dto.PrescriptionForm;
import com.medicore.hms.dto.PrescriptionView;
import com.medicore.hms.service.PrescriptionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PrescriptionController {

    private final PrescriptionService service;

    public PrescriptionController(PrescriptionService service) {
        this.service = service;
    }

    @GetMapping("/api/patient/prescriptions")
    public List<PrescriptionView> mine(Authentication auth) {
        return service.forPatient(Long.valueOf(auth.getName()));
    }

    @GetMapping("/api/doctor/patients/{patientId}/prescriptions")
    public List<PrescriptionView> forPatient(Authentication auth, @PathVariable Long patientId) {
        return service.forDoctor(Long.valueOf(auth.getName()), patientId);
    }

    @PostMapping("/api/doctor/appointments/{id}/prescription")
    public PrescriptionView write(Authentication auth, @PathVariable Long id,
                                  @Valid @RequestBody PrescriptionForm form) {
        return service.write(Long.valueOf(auth.getName()), id, form);
    }
}
