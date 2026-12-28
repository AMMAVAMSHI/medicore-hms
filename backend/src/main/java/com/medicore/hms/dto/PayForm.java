package com.medicore.hms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PayForm(@NotBlank @Pattern(regexp = "CARD|UPI|CASH") String method) {
}
