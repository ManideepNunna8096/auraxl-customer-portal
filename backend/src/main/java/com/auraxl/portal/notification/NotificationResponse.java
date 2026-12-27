package com.auraxl.portal.notification;

import java.time.Instant;

public record NotificationResponse(
        Long id,
        String title,
        String message,
        String link,
        boolean read,
        Instant createdAt) {

    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(
                n.getId(), n.getTitle(), n.getMessage(), n.getLink(), n.isRead(), n.getCreatedAt());
    }
}