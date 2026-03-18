package com.mercedesbenz.om.common.notification.sender.impl;

import com.mercedesbenz.om.common.dto.email.Attachment;
import com.mercedesbenz.om.common.dto.email.Notification;
import com.mercedesbenz.om.common.notification.sender.EmailSenderService;
import com.mercedesbenz.om.common.property.EmailProperty;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class EmailSenderServiceTest {
    @Mock
    private JavaMailSender emailSender;

    @Mock
    private MimeMessage mimeMessage;

    @Mock
    private EmailProperty emailProperty;

    @Captor
    ArgumentCaptor<MimeMessage> mimeMessageCaptor;

    private EmailSenderService emailSenderService;

    private static final String FROM_ADDRESS = "no-reply@mercedes-benz.com";

    @BeforeEach
    public void before() {
        mimeMessage = new MimeMessage((Session) null);
        when(emailProperty.sender()).thenReturn(FROM_ADDRESS);
        when(emailSender.createMimeMessage()).thenReturn(mimeMessage);
        emailSenderService = new EmailSenderServiceImpl(emailSender, emailProperty);
    }

    /*@Test
    void sendTest() throws Exception {
        var testNotification = getTestNotification();
        emailSenderService.send(testNotification);

        verify(emailSender).send(mimeMessageCaptor.capture());
        var actualMessage = mimeMessageCaptor.getValue();
        var fromEmail = actualMessage.getFrom()[0];
        var recipientEmail = actualMessage.getAllRecipients()[0];
        var subject = actualMessage.getSubject();

        assertEquals(FROM_ADDRESS, fromEmail.toString());
        assertEquals(testNotification.getRecipient(), recipientEmail.toString());
        assertEquals(testNotification.getSubject(), subject);
    }*/

    private Notification getTestNotification() {
        return Notification.builder()
                .body("<p>Body</p>")
                .subject("Subject")
                .recipient("test@test.com")
                .attachments(List.of(new Attachment("attachment1", new byte[0])))
                .bcc("test@test.com")
                .build();
    }

    @Test
    void isApplicableToTest() {
        assertTrue(emailSenderService.isApplicableTo(getTestNotification()));
    }
}
