package com.medicore.hms.controller;

import com.medicore.hms.dto.DoctorForm;
import com.medicore.hms.dto.DoctorView;
import com.medicore.hms.dto.HoursEntry;
import com.medicore.hms.service.AppointmentService;
import com.medicore.hms.service.DoctorService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DoctorController {

    private static final DateTimeFormatter HHMM = DateTimeFormatter.ofPattern("HH:mm");

    private final DoctorService doctors;
    private final AppointmentService appointments;

    public DoctorController(DoctorService doctors, AppointmentService appointments) {
        this.doctors = doctors;
        this.appointments = appointments;
    }

    @GetMapping("/api/doctors")
    public List<DoctorView> browse(@RequestParam(required = false) Long departmentId) {
        return doctors.list(departmentId, false);
    }

    @GetMapping("/api/doctors/{id}/slots")
    public List<String> slots(@PathVariable Long id, @RequestParam LocalDate date) {
        return appointments.freeSlots(id, date).stream().map((LocalTime t) -> t.format(HHMM)).toList();
    }

    @GetMapping("/api/doctor/hours")
    public List<HoursEntry> myHours(Authentication auth) {
        return doctors.hours(myId(auth));
    }

    @PutMapping("/api/doctor/hours")
    public List<HoursEntry> saveHours(Authentication auth, @RequestBody List<@Valid HoursEntry> entries) {
        return doctors.saveHours(myId(auth), entries);
    }

    @GetMapping("/api/admin/doctors")
    public List<DoctorView> all() {
        return doctors.list(null, true);
    }

    @PostMapping("/api/admin/doctors")
    @ResponseStatus(HttpStatus.CREATED)
    public DoctorView create(@Valid @RequestBody DoctorForm form) {
        return doctors.create(form);
    }

    @PutMapping("/api/admin/doctors/{id}")
    public DoctorView update(@PathVariable Long id, @Valid @RequestBody DoctorForm form) {
        return doctors.update(id, form);
    }

    @PatchMapping("/api/admin/doctors/{id}/active")
    public DoctorView setActive(@PathVariable Long id, @RequestParam boolean value) {
        return doctors.setActive(id, value);
    }

    private Long myId(Authentication auth) {
        return doctors.forUser(Long.valueOf(auth.getName())).getId();
    }
}
