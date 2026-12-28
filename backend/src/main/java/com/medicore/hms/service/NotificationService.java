package com.medicore.hms.service;

import com.medicore.hms.entity.Notification;
import com.medicore.hms.repository.NotificationRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class NotificationService {
    private final NotificationRepository repo;

    public NotificationService(NotificationRepository repo) {
        this.repo = repo;
    }

    public void send(Long userId, String message) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setMessage(message);
        n.setCreatedAt(Instant.now());
        repo.save(n);
    }

    public List<Notification> latest(Long userId) {
        return repo.findTop20ByUserIdOrderByIdDesc(userId);
    }

    public void markAllSeen(Long userId) {
        repo.findByUserIdAndSeenFalse(userId).forEach(n -> n.setSeen(true));
    }
}
