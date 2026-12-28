package com.medicore.hms.service;

import com.medicore.hms.dto.PaymentView;
import com.medicore.hms.entity.Payment;
import com.medicore.hms.entity.PaymentStatus;
import com.medicore.hms.exception.ApiException;
import com.medicore.hms.repository.PaymentRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepository payments;
    private final Clock clock;

    public PaymentService(PaymentRepository payments, Clock clock) {
        this.payments = payments;
        this.clock = clock;
    }

    public List<PaymentView> forPatient(Long patientId) {
        return payments.findByAppointmentPatientIdOrderByIdDesc(patientId)
                .stream().map(PaymentView::of).toList();
    }

    public PaymentView pay(Long patientId, Long paymentId, String method) {
        Payment payment = payments.findById(paymentId)
                .filter(p -> p.getAppointment().getPatient().getId().equals(patientId))
                .orElseThrow(() -> ApiException.notFound("Payment"));
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw ApiException.conflict("This payment is not awaiting payment");
        }
        payment.pay(method, LocalDateTime.now(clock));
        return PaymentView.of(payment);
    }
}
