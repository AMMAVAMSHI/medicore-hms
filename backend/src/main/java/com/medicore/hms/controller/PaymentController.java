package com.medicore.hms.controller;

import com.medicore.hms.dto.PayForm;
import com.medicore.hms.dto.PaymentView;
import com.medicore.hms.service.PaymentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Simulated payment gateway: no card or bank details are ever collected.
 */
@RestController
@RequestMapping("/api/patient/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @GetMapping
    public List<PaymentView> mine(Authentication auth) {
        return service.forPatient(Long.valueOf(auth.getName()));
    }

    @PostMapping("/{id}/pay")
    public PaymentView pay(Authentication auth, @PathVariable Long id, @Valid @RequestBody PayForm form) {
        return service.pay(Long.valueOf(auth.getName()), id, form.method());
    }
}
