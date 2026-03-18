package com.mercedesbenz.om.common.notification.service;


import com.mercedesbenz.om.common.notification.event.NotificationEvent;

public interface NotificationService {
    <T extends NotificationEvent> void sendNotification(T emailEvent);
}
