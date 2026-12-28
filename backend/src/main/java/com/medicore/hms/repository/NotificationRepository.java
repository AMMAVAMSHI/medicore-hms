package com.medicore.hms.repository;

import com.medicore.hms.entity.Notification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findTop20ByUserIdOrderByIdDesc(Long userId);

    List<Notification> findByUserIdAndSeenFalse(Long userId);
}
