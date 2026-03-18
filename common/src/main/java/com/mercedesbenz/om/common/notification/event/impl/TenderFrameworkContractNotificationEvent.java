package com.mercedesbenz.om.common.notification.event.impl;

import java.util.List;

import com.mercedesbenz.om.common.dto.email.Attachment;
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
public class TenderFrameworkContractNotificationEvent implements NotificationEvent {

    private String subjectCN;
    private String contractNumber;
    private String recipient;
    private Boolean isNew;
    private List<String> portfolioModelNames;
    private List<Attachment> attachments;

    @Override
    public EmailType getEmailType() {
        return EmailType.TENDER_FRAMEWORK_CONTRACT;
    }

    @Override
    public boolean supportAttachment() {
        return true;
    }
}

