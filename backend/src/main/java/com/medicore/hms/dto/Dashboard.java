package com.medicore.hms.dto;

import java.time.LocalDate;
import java.util.List;

public record Dashboard(LocalDate from, LocalDate to, Totals totals, List<Count> byDepartment,
                        List<DoctorCount> byDoctor, List<DayCount> daily) {
}
