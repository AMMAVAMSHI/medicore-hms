package com.medicore.hms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record LeaveForm(@NotNull LocalDate startDate, @NotNull LocalDate endDate,
                        @NotBlank String reason) {
}
