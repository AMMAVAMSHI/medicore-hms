package com.medicore.hms.dto;

import com.medicore.hms.entity.Doctor;
import com.medicore.hms.entity.User;
import java.math.BigDecimal;

public record DoctorView(Long id, String name, String email, String phone, Long departmentId,
                         String department, String specialization, int experienceYears,
                         BigDecimal fee, String bio, boolean active) {
    public static DoctorView of(Doctor d) {
        User u = d.getUser();
        return new DoctorView(d.getId(), u.getName(), u.getEmail(), u.getPhone(),
                d.getDepartment().getId(), d.getDepartment().getName(), d.getSpecialization(),
                d.getExperienceYears(), d.getFee(), d.getBio(), u.isActive());
    }
}
