package com.medicore.hms.dto;

import jakarta.validation.constraints.NotNull;
import java.time.DayOfWeek;
import java.time.LocalTime;

public record HoursEntry(@NotNull DayOfWeek day, @NotNull LocalTime start, @NotNull LocalTime end) {
}
