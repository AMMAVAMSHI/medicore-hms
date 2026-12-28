package com.medicore.hms.controller;

import com.medicore.hms.entity.Notification;
import com.medicore.hms.service.NotificationService;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @GetMapping
    public List<Notification> mine(Authentication auth) {
        return service.latest(Long.valueOf(auth.getName()));
    }

    @PostMapping("/read")
    public void read(Authentication auth) {
        service.markAllSeen(Long.valueOf(auth.getName()));
    }
}
