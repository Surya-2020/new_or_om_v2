package com.mercedesbenz.om.common.notification.provider.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import com.mercedesbenz.om.common.dto.email.EmailType;
import com.mercedesbenz.om.common.dto.email.NotificationTemplateData;
import com.mercedesbenz.om.common.exception.InvalidEventException;
import com.mercedesbenz.om.common.notification.event.NotificationEvent;
import com.mercedesbenz.om.common.notification.event.impl.SalesKpiMonthlyReportNotificationEvent;
import com.mercedesbenz.om.common.notification.provider.EmailDataProvider;
import com.mercedesbenz.om.common.property.EmailProperty;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SalesKpiMonthlyReportDataProvider implements EmailDataProvider<SalesKpiMonthlyReportNotificationEvent> {
	
    private final EmailProperty emailProperty;
	
    @Override
    public List<NotificationTemplateData> provideTemplateData(SalesKpiMonthlyReportNotificationEvent event) {
        validateEvent(event);
        return Arrays.stream(
                emailProperty.sales().recipients().split(",")
        ).map(
                recipient -> NotificationTemplateData.builder()
                        .recipient(recipient)
                        .attachments(event.getAttachments())
                        .build()
        ).toList();
    }

    private void validateEvent(SalesKpiMonthlyReportNotificationEvent event) {
        if (Objects.isNull(event) || CollectionUtils.isEmpty(event.getAttachments())) {
            throw new InvalidEventException();
        }
    }

    @Override
    public boolean isApplicableTo(NotificationEvent notificationEvent) {
        return notificationEvent.getEmailType()
                .equals(EmailType.SALES_KPI_MONTHLY_REPORT);
    }
}