package com.mercedesbenz.om.common.notification.sender;


import com.mercedesbenz.om.common.dto.email.Notification;

public interface EmailSenderService {
    void send(Notification notification);

    boolean isApplicableTo(Notification notification);
}
