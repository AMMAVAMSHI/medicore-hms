package com.medicore.hms.entity;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;

@Embeddable
public record Medicine(@NotBlank String name, @NotBlank String dosage, @NotBlank String frequency,
                       @NotBlank String duration, String instructions) {
}
