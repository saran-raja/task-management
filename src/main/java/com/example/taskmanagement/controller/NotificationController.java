package com.example.taskmanagement.controller;

import com.example.taskmanagement.entity.Notification;
import com.example.taskmanagement.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for managing user notifications.
 * Provides endpoints for retrieving, creating, and managing notifications.
 */
@Tag(name = "Notifications", description = "Endpoints for managing user notifications")
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    @Operation(
        summary = "List all notifications for current user",
        description = "Retrieves all notifications for the currently authenticated user, ordered by creation date (newest first).",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved notifications")
        }
    )
    @GetMapping
    public ResponseEntity<List<Notification>> list() {
        String userId = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        List<Notification> notifications = notificationService.getNotifications(UUID.fromString(userId));
        return ResponseEntity.ok(notifications);
    }

    @Operation(
        summary = "Get a specific notification",
        description = "Retrieves a specific notification by its ID. Users can only access their own notifications.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved notification"),
            @ApiResponse(responseCode = "403", description = "Not authorized to access this notification"),
            @ApiResponse(responseCode = "404", description = "Notification not found")
        }
    )
    @GetMapping("/{id}")
    public ResponseEntity<Notification> get(
            @Parameter(description = "ID of the notification to retrieve", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id) {
        Optional<Notification> notification = notificationService.getNotification(id);
        return notification.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Create a new notification",
        description = "Creates a new notification. Typically used by the system to notify users of events.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully created notification"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
        }
    )
    @PostMapping
    public ResponseEntity<Notification> create(
            @Parameter(description = "Notification details", required = true)
            @RequestBody Notification notification) {
        return ResponseEntity.ok(notificationService.createNotification(notification));
    }

    @Operation(
        summary = "Mark notification as read",
        description = "Marks a specific notification as read for the current user.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully marked notification as read"),
            @ApiResponse(responseCode = "403", description = "Not authorized to update this notification"),
            @ApiResponse(responseCode = "404", description = "Notification not found")
        }
    )
    @PostMapping("/{id}/read")
    public ResponseEntity<Notification> markAsRead(
            @Parameter(description = "ID of the notification to mark as read", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id) {
        String userId = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Notification notification = notificationService.markAsRead(id, UUID.fromString(userId));
        return ResponseEntity.ok(notification);
    }

    @Operation(
        summary = "Get notification preferences",
        description = "Retrieves the notification preferences for the current user.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved notification preferences")
        }
    )
    @GetMapping("/preferences")
    public ResponseEntity<String> getPreferences() {
        String userId = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String prefs = notificationService.getPreferences(UUID.fromString(userId));
        return ResponseEntity.ok(prefs);
    }

    @Operation(
        summary = "Update notification preferences",
        description = "Updates the notification preferences for the current user.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Successfully updated notification preferences")
        }
    )
    @PutMapping("/preferences")
    public ResponseEntity<String> updatePreferences(
            @Parameter(description = "JSON string containing notification preferences", required = true, example = "{\"email\": true, \"push\": false}")
            @RequestBody String preferences) {
        String userId = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        notificationService.setPreferences(UUID.fromString(userId), preferences);
        return ResponseEntity.ok().build();
    }
}
