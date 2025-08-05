package com.example.taskmanagement.service.impl;

import com.example.taskmanagement.entity.Notification;
import com.example.taskmanagement.repository.NotificationRepository;
import com.example.taskmanagement.service.NotificationService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;
    // In-memory preferences store for demonstration
    private final Map<UUID, String> preferences = new ConcurrentHashMap<>();

    @Override
    @Transactional
    public Notification createNotification(Notification notification) {
        notification.setId(null);
        notification.setCreatedAt(Instant.now());
        notification.setRead(false);
        return notificationRepository.save(notification);
    }

    @Override
    public List<Notification> getNotifications(UUID userId) {
        return notificationRepository.findByUserId(userId);
    }

    @Override
    public Optional<Notification> getNotification(UUID id) {
        return notificationRepository.findById(id);
    }

    @Override
    @Transactional
    public Notification markAsRead(UUID id, UUID userId) {
        Notification notification = notificationRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Notification not found"));
        if (!notification.getUserId().equals(userId))
            throw new SecurityException("Not allowed");
        notification.setRead(true);
        return notificationRepository.save(notification);
    }

    @Override
    public void setPreferences(UUID userId, String preferencesJson) {
        preferences.put(userId, preferencesJson);
    }

    @Override
    public String getPreferences(UUID userId) {
        return preferences.getOrDefault(userId, "{}");
    }
}
