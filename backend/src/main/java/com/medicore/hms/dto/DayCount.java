package com.medicore.hms.dto;

import java.time.LocalDate;

public record DayCount(LocalDate date, long visits) {
}
