package io.github.sachintha_madubashana.retech.retechrepairmanagement.manager;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.Notification;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.AlertMessage;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.view.component.notification.ForegroundOverlay;

public class NotificationManager {
    private final ForegroundOverlay overlay;

    public NotificationManager(ForegroundOverlay overlay) {
        this.overlay = overlay;
    }

    public void showNotification(Notification notification) {
        AlertMessage alert = new AlertMessage(
                notification.getTitle(),
                notification.getMessage(),
                notification.getType()
        );

        overlay.show(alert);
    }

}
