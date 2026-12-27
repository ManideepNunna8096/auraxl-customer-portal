package com.auraxl.portal.notification;

import com.auraxl.portal.request.RequestStatus;
import com.auraxl.portal.request.TestRequest;
import com.auraxl.portal.request.TransitionGuard;
import com.auraxl.portal.user.AppUser;
import org.springframework.stereotype.Component;

@Component
public class NotificationTransitionGuard implements TransitionGuard {

    private final NotificationService notificationService;

    public NotificationTransitionGuard(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public void afterTransition(TestRequest request, RequestStatus from, RequestStatus to) {
        String title = "%s moved to %s".formatted(request.getRequestNo(), to);
        String message = "Request \"%s\" (%s) changed status from %s to %s."
                .formatted(request.getTitle(), request.getRequestNo(), from, to);
        String link = "/requests/" + request.getId();

        AppUser customer = request.getCreatedBy();
        AppUser engineer = request.getEngineer();

        notificationService.notifyUser(customer, title, message, link);
        if (engineer != null && !engineer.getId().equals(customer.getId())) {
            notificationService.notifyUser(engineer, title, message, link);
        }
    }
}