package com.medicore.hms.dto;

import com.medicore.hms.entity.Payment;
import com.medicore.hms.entity.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record PaymentView(Long id, Long appointmentId, LocalDate date, String doctorName,
                          BigDecimal amount, PaymentStatus status, String method, String reference,
                          LocalDateTime paidAt) {
    public static PaymentView of(Payment p) {
        var a = p.getAppointment();
        return new PaymentView(p.getId(), a.getId(), a.getDate(), a.getDoctor().getUser().getName(),
                p.getAmount(), p.getStatus(), p.getMethod(), p.getReference(), p.getPaidAt());
    }
}
