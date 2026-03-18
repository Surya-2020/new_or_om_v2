package com.mercedesbenz.om.common.notification.provider;

import com.mercedesbenz.om.common.dto.email.NotificationTemplateData;
import com.mercedesbenz.om.common.notification.event.NotificationEvent;

import java.util.List;

public interface EmailDataProvider<T extends NotificationEvent> {
    List<NotificationTemplateData> provideTemplateData(T event);

    boolean isApplicableTo(NotificationEvent notificationEvent);
}

