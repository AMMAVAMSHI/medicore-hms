package com.medicore.hms.controller;

import com.medicore.hms.dto.AppointmentView;
import com.medicore.hms.dto.BookingForm;
import com.medicore.hms.dto.CancelForm;
import com.medicore.hms.dto.RescheduleForm;
import com.medicore.hms.service.AppointmentService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AppointmentController {

    private final AppointmentService service;

    public AppointmentController(AppointmentService service) {
        this.service = service;
    }

    @GetMapping("/api/patient/appointments")
    public List<AppointmentView> mine(Authentication auth) {
        return service.forPatient(userId(auth));
    }

    @PostMapping("/api/patient/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentView book(Authentication auth, @Valid @RequestBody BookingForm f) {
        return service.book(userId(auth), f.doctorId(), f.date(), f.time(), f.treatmentId(), f.reason());
    }

    @PostMapping("/api/patient/appointments/{id}/cancel")
    public AppointmentView cancel(Authentication auth, @PathVariable Long id) {
        return service.cancelByPatient(userId(auth), id);
    }

    @GetMapping("/api/doctor/appointments")
    public List<AppointmentView> doctorAppointments(Authentication auth,
                                                    @RequestParam(required = false) LocalDate date) {
        return service.forDoctor(userId(auth), date);
    }

    @PostMapping("/api/doctor/appointments/{id}/no-show")
    public AppointmentView noShow(Authentication auth, @PathVariable Long id) {
        return service.markNoShow(userId(auth), id);
    }

    @GetMapping("/api/doctor/patients/{patientId}/history")
    public List<AppointmentView> history(Authentication auth, @PathVariable Long patientId) {
        return service.history(userId(auth), patientId);
    }

    @GetMapping("/api/admin/appointments")
    public List<AppointmentView> all() {
        return service.all();
    }

    @PostMapping("/api/admin/appointments/{id}/reschedule")
    public AppointmentView reschedule(@PathVariable Long id, @Valid @RequestBody RescheduleForm f) {
        return service.reschedule(id, f.date(), f.time(), f.note());
    }

    @PostMapping("/api/admin/appointments/{id}/cancel")
    public AppointmentView adminCancel(@PathVariable Long id, @Valid @RequestBody CancelForm f) {
        return service.cancelByAdmin(id, f.note());
    }

    private static Long userId(Authentication auth) {
        return Long.valueOf(auth.getName());
    }
}
