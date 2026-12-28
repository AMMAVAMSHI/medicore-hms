package com.medicore.hms.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/** password is required on create and optional on update. */
public record DoctorForm(@NotBlank String name, @NotBlank @Email String email, String password,
                         String phone, @NotNull Long departmentId, @NotBlank String specialization,
                         @Min(0) int experienceYears, @NotNull @DecimalMin("0") BigDecimal fee,
                         String bio) {
}
