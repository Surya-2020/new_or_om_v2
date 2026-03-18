package com.mercedesbenz.om.common.notification.provider.impl;

import com.mercedesbenz.om.common.dto.email.Attachment;
import com.mercedesbenz.om.common.dto.email.NotificationTemplateData;
import com.mercedesbenz.om.common.notification.event.impl.TenderFrameworkContractNotificationEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TenderFrameworkContractDataProviderTest {

    private TenderFrameworkContractDataProvider provider;

    @BeforeEach
    public void setUp() {
        this.provider = new TenderFrameworkContractDataProvider();
    }

    @Test
    void templateDataNotNullTest() {
        NotificationTemplateData result = provider.provideTemplateData(getTestEvent()).get(0);
        assertEquals("Recipient", result.getRecipient());
        assertEquals("attachment1", result.getAttachments().get(0).getName());
        assertEquals("subject-CN", result.getData().get("subjectCN"));
        assertEquals("CN", result.getData().get("contractNumber"));
        assertEquals(List.of("portfolio1", "portfolio2"), result.getData().get("portfolioModelNames"));
        assertEquals(true, result.getData().get("isNew"));
    }

    private TenderFrameworkContractNotificationEvent getTestEvent() {
        return TenderFrameworkContractNotificationEvent.builder()
                .subjectCN("subject-CN")
                .contractNumber("CN")
                .portfolioModelNames(List.of("portfolio1","portfolio2"))
                .isNew(true)
                .attachments(List.of(Attachment.builder().name("attachment1").build()))
                .recipient("Recipient")
                .build();
    }
}
