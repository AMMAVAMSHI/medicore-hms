package com.medicore.hms.dto;

import com.medicore.hms.entity.AppointmentStatus;
import com.medicore.hms.entity.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentView(Long id, LocalDate date, LocalTime time, AppointmentStatus status,
                              String reason, String note, Long patientId, String patientName,
                              Long doctorId, String doctorName, String department, String treatment,
                              Long paymentId, BigDecimal fee, PaymentStatus paymentStatus,
                              boolean hasPrescription, boolean needsReschedule) {
}
