package com.medicore.hms.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    private Appointment appointment;

    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status = PaymentStatus.PENDING;

    private String method;
    private String reference;
    private LocalDateTime paidAt;

    public Payment(Appointment appointment, BigDecimal amount) {
        this.appointment = appointment;
        this.amount = amount;
    }

    public void pay(String method, LocalDateTime when) {
        this.status = PaymentStatus.PAID;
        this.method = method;
        this.paidAt = when;
        this.reference = "DEMO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /** Called when the appointment is cancelled. */
    public void void_() {
        this.status = status == PaymentStatus.PAID ? PaymentStatus.REFUNDED : PaymentStatus.VOID;
    }
}
