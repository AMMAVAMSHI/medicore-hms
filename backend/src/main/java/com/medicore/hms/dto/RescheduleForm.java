package com.medicore.hms.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;

public record RescheduleForm(@NotNull LocalDate date, @NotNull LocalTime time,
                             @Size(max = 250) String note) {
}
