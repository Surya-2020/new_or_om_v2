package com.mercedesbenz.om.common.notification.event;

import com.mercedesbenz.om.common.dto.email.EmailType;

public interface NotificationEvent {
    EmailType getEmailType();

    boolean supportAttachment();
}
