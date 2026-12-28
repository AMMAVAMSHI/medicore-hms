package com.medicore.hms.dto;

import java.math.BigDecimal;

public record Totals(long appointments, long completed, long booked, long cancelled, BigDecimal revenue,
                     long patients, long doctors, long pendingLeaves, long needsReschedule) {
}
