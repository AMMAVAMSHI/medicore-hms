package com.medicore.hms.controller;

import com.medicore.hms.dto.Dashboard;
import com.medicore.hms.service.DashboardService;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/api/admin/dashboard")
    public Dashboard dashboard(@RequestParam(required = false) LocalDate from,
                               @RequestParam(required = false) LocalDate to) {
        return service.dashboard(from, to);
    }
}
