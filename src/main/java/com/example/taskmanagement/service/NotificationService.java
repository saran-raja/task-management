package com.example.taskmanagement.service;

import com.example.taskmanagement.entity.Notification;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationService {
    Notification createNotification(Notification notification);
    List<Notification> getNotifications(UUID userId);
    Optional<Notification> getNotification(UUID id);
    Notification markAsRead(UUID id, UUID userId);
    void setPreferences(UUID userId, String preferencesJson);
    String getPreferences(UUID userId);
}
