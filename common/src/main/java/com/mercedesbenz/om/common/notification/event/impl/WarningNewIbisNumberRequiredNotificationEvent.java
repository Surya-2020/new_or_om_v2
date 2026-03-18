package com.mercedesbenz.om.common.notification.event.impl;

import com.mercedesbenz.om.common.dto.email.EmailType;
import com.mercedesbenz.om.common.notification.event.NotificationEvent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WarningNewIbisNumberRequiredNotificationEvent implements NotificationEvent {

    private String portfolioModel;

    @Override
    public EmailType getEmailType() {
        return EmailType.WARNING_NEW_IBIS_NUMBER_REQUIRED;
    }

    @Override
    public boolean supportAttachment() {
        return true;
    }
}
