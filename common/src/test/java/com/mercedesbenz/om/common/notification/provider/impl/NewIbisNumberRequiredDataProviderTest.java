package com.mercedesbenz.om.common.notification.provider.impl;

import com.mercedesbenz.om.common.exception.InvalidEventException;
import com.mercedesbenz.om.common.notification.event.impl.NewIbisNumberRequiredNotificationEvent;
import com.mercedesbenz.om.common.property.EmailProperty;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.AssertionErrors.assertTrue;

@ExtendWith(MockitoExtension.class)
class NewIbisNumberRequiredDataProviderTest {

    public static final String VEHICLES_LEFT = "vehiclesLeft";
    public static final String PORTFOLIO_MODEL = "portfolioModel";

    @Mock
    private EmailProperty emailProperty;
    @Mock
    private EmailProperty.BWFPS bwfps;

    private NewIbisNumberRequiredDataProvider provider;

    @BeforeEach
    public void setUp() {
        this.provider = new NewIbisNumberRequiredDataProvider(emailProperty);
    }

    @Test
    void templateDataNotNullTest() {
        when(emailProperty.bwfps()).thenReturn(bwfps);
        when(bwfps.recipient()).thenReturn("test@test.com");

        var event = getTestEvent();
        var templateData = provider.provideTemplateData(event);

        assertNotNull(templateData, "Template data should not be null");
    }

    @Test
    void isApplicableToTest() {
        var event = getTestEvent();

        assertTrue("Provider should be applicable to event type: "
                + event.getClass().getSimpleName(), provider.isApplicableTo(event));
    }

    @Test
    void throwsIfEventNullTest() {
        assertThrows(InvalidEventException.class,
                () -> provider.provideTemplateData(null));
    }

    private NewIbisNumberRequiredNotificationEvent getTestEvent() {
        return NewIbisNumberRequiredNotificationEvent.builder()
                .portfolioModel(PORTFOLIO_MODEL)
                .vehiclesLeft(VEHICLES_LEFT)
                .build();
    }
}
