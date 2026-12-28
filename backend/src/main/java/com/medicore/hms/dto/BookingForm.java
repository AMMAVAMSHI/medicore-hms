package com.medicore.hms.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;

public record BookingForm(@NotNull Long doctorId, @NotNull LocalDate date, @NotNull LocalTime time,
                          Long treatmentId, @Size(max = 250) String reason) {
}
