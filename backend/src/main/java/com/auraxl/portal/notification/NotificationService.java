package com.auraxl.portal.notification;

import com.auraxl.portal.mail.EmailService;
import com.auraxl.portal.user.AppUser;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NotificationService {

    private final NotificationRepository notifications;
    private final EmailService emailService;

    public NotificationService(NotificationRepository notifications, EmailService emailService) {
        this.notifications = notifications;
        this.emailService = emailService;
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> listForUser(Long userId) {
        return notifications.findTop50ByUserIdOrderByCreatedAtDescIdDesc(userId).stream()
                .map(NotificationResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount(Long userId) {
        return notifications.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public NotificationResponse markRead(Long id, Long userId) {
        Notification n = notifications.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Notification not found"));
        n.markRead();
        return NotificationResponse.from(notifications.saveAndFlush(n));
    }

    @Transactional
    public void markAllRead(Long userId) {
        notifications.markAllReadByUserId(userId);
    }

    @Transactional
    public void notifyUser(AppUser user, String title, String message, String link) {
        if (user == null || !user.isEnabled()) {
            return;
        }
        notifications.save(new Notification(user, title, message, link));

        String fullLink = (link == null || link.isBlank())
                ? emailService.getFrontendUrl()
                : emailService.getFrontendUrl() + link;

        String body = """
                Hello %s,

                %s

                Open in AuraXL Customer Portal:
                %s

                — AuraXL (Auraexcel Pvt Ltd)
                """.formatted(user.getFullName(), message, fullLink);

        emailService.send(user.getEmail(), "[AuraXL] " + title, body);
    }
}