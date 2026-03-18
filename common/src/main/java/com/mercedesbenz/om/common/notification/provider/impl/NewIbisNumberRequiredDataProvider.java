package com.mercedesbenz.om.common.notification.provider.impl;

import com.mercedesbenz.om.common.dto.email.EmailType;
import com.mercedesbenz.om.common.dto.email.NotificationTemplateData;
import com.mercedesbenz.om.common.exception.InvalidEventException;
import com.mercedesbenz.om.common.notification.event.NotificationEvent;
import com.mercedesbenz.om.common.notification.event.impl.NewIbisNumberRequiredNotificationEvent;
import com.mercedesbenz.om.common.notification.provider.EmailDataProvider;
import com.mercedesbenz.om.common.property.EmailProperty;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class NewIbisNumberRequiredDataProvider implements EmailDataProvider<NewIbisNumberRequiredNotificationEvent> {

    private final EmailProperty emailProperty;

    public static final String PORTFOLIO_MODEL = "portfolioModel";
    public static final String VEHICLES_LEFT = "vehiclesLeft";

    @Override
    public List<NotificationTemplateData> provideTemplateData(NewIbisNumberRequiredNotificationEvent event) {
        validateEvent(event);

        return List.of(NotificationTemplateData.builder()
                .data(Map.of(PORTFOLIO_MODEL, event.getPortfolioModel(),
                        VEHICLES_LEFT, event.getVehiclesLeft()))
                .recipient(emailProperty.bwfps().recipient())
                .build());
    }

    private void validateEvent(NewIbisNumberRequiredNotificationEvent event) {
        if (Objects.isNull(event) ||
                StringUtils.isBlank(event.getPortfolioModel()) ||
                StringUtils.isBlank(event.getVehiclesLeft())) {
            throw new InvalidEventException();
        }
    }

    @Override
    public boolean isApplicableTo(NotificationEvent notificationEvent) {
        return notificationEvent.getEmailType().equals(EmailType.NEW_IBIS_NUMBER_REQUIRED);
    }
}
