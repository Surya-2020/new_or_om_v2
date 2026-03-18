package com.mercedesbenz.om.common.notification.provider.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import com.mercedesbenz.om.common.dto.email.EmailType;
import com.mercedesbenz.om.common.dto.email.NotificationTemplateData;
import com.mercedesbenz.om.common.exception.InvalidEventException;
import com.mercedesbenz.om.common.notification.event.NotificationEvent;
import com.mercedesbenz.om.common.notification.event.impl.TenderFrameworkContractNotificationEvent;
import com.mercedesbenz.om.common.notification.provider.EmailDataProvider;

@Service
public class TenderFrameworkContractDataProvider implements EmailDataProvider<TenderFrameworkContractNotificationEvent> {

    public static final String SUBJECT_CN = "subjectCN";
    public static final String CONTRACT_NUMBER = "contractNumber";
    public static final String PORTFOLIO_MODEL_NAMES = "portfolioModelNames";
    public static final String IS_NEW = "isNew";

    @Override
    public List<NotificationTemplateData> provideTemplateData(TenderFrameworkContractNotificationEvent event) {
        validateEvent(event);
        HashMap<String, Object> data = new HashMap<>();
            data.put(SUBJECT_CN, event.getSubjectCN());
            data.put(CONTRACT_NUMBER, event.getContractNumber());
            data.put(PORTFOLIO_MODEL_NAMES, event.getPortfolioModelNames());
            data.put(IS_NEW, event.getIsNew());

        return List.of(NotificationTemplateData.builder()
                .data(data)
                .recipient(event.getRecipient())
                .attachments(event.getAttachments())
                .build());
    }

    private void validateEvent(TenderFrameworkContractNotificationEvent event) {
        if (Objects.isNull(event) ||
                StringUtils.isBlank(event.getContractNumber()) ||
                StringUtils.isBlank(event.getRecipient()) ||
                CollectionUtils.isEmpty(event.getAttachments())) {
            throw new InvalidEventException();
        }
    }

    @Override
    public boolean isApplicableTo(NotificationEvent notificationEvent) {
        return notificationEvent.getEmailType()
                .equals(EmailType.TENDER_FRAMEWORK_CONTRACT);
    }
}