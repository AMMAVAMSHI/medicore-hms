package com.medicore.hms.controller;

import com.medicore.hms.dto.Balance;
import com.medicore.hms.dto.Decision;
import com.medicore.hms.dto.LeaveForm;
import com.medicore.hms.dto.LeaveView;
import com.medicore.hms.service.LeaveService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LeaveController {

    private final LeaveService leaves;

    public LeaveController(LeaveService leaves) {
        this.leaves = leaves;
    }

    @GetMapping("/api/doctor/leaves")
    public List<LeaveView> mine(Authentication auth) {
        return leaves.forDoctor(Long.valueOf(auth.getName()));
    }

    @GetMapping("/api/doctor/leaves/balance")
    public Balance balance(Authentication auth) {
        return leaves.balance(Long.valueOf(auth.getName()));
    }

    @PostMapping("/api/doctor/leaves")
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveView request(Authentication auth, @Valid @RequestBody LeaveForm form) {
        return leaves.request(Long.valueOf(auth.getName()), form.startDate(), form.endDate(), form.reason());
    }

    @PostMapping("/api/doctor/leaves/{id}/cancel")
    public LeaveView cancel(Authentication auth, @PathVariable Long id) {
        return leaves.cancel(Long.valueOf(auth.getName()), id);
    }

    @GetMapping("/api/admin/leaves")
    public List<LeaveView> all() {
        return leaves.all();
    }

    @PostMapping("/api/admin/leaves/{id}/decision")
    public LeaveView decide(@PathVariable Long id, @Valid @RequestBody Decision decision) {
        return leaves.decide(id, decision.approve(), decision.note());
    }
}
