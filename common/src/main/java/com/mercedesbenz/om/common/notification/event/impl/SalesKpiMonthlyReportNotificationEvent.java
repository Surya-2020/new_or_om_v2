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
public class SalesKpiMonthlyReportNotificationEvent implements NotificationEvent {

    private List<Attachment> attachments;

    @Override
    public EmailType getEmailType() {
        return EmailType.SALES_KPI_MONTHLY_REPORT;
    }

    @Override
    public boolean supportAttachment() {
        return true;
    }
}

