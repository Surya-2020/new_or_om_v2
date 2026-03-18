package com.mercedesbenz.om.common.notification.sender.impl;


import com.mercedesbenz.om.common.dto.email.Notification;
import com.mercedesbenz.om.common.notification.sender.EmailSenderService;
import com.mercedesbenz.om.common.property.EmailProperty;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Properties;


@Slf4j
@Service
@RequiredArgsConstructor
public class EmailSenderServiceImpl implements EmailSenderService {

    private final JavaMailSender mailSender;
    private final EmailProperty emailProperty;

    @Override
    @Async("AsyncTaskExecutor")
    public void send(Notification notification) {
        // Configure custom truststore for JavaMail SSL/TLS
        JavaMailSenderImpl mailSenderImpl = (JavaMailSenderImpl) mailSender;
        Properties props = mailSenderImpl.getJavaMailProperties();

        String javaHome = System.getProperty("java.home");
        String trustStorePath = javaHome + "/lib/security/java.keystore";

        props.put("mail.smtp.ssl.trust", "*");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.ssl.checkserveridentity", "false");

        // Set custom truststore
        System.setProperty("javax.net.ssl.trustStore", trustStorePath);
        System.setProperty("javax.net.ssl.trustStorePassword", "password");
        System.setProperty("javax.net.ssl.trustStoreType", "JKS");

        var mimeMessage = mailSender.createMimeMessage();
        try {
            var mmh = new MimeMessageHelper(mimeMessage, true, emailProperty.encoding());

            mmh.setFrom(emailProperty.sender());
            mmh.setTo(notification.getRecipient());
            if (notification.supportBcc()) {
                mmh.setBcc(notification.getBcc());
            }
            if (notification.supportAttachments()) {
                for (var attachment : notification.getAttachments()) {
                    mmh.addAttachment(attachment.getName(),
                            new ByteArrayResource(attachment.getContent()));
                }
            }
            mmh.setSubject(notification.getSubject());
            mmh.setText(notification.getBody(), true);
        } catch (MessagingException e) {
            log.error(e.getMessage(), e);
        }
        log.info("Trying to send email, recipient: {}, sender: {}, subject: {}, text: {}",
                notification.getRecipient(), emailProperty.sender(), notification.getSubject(), notification.getBody());

        mailSender.send(mimeMessage);
        log.info("Successfully sent notification");
    }

    @Override
    public boolean isApplicableTo(Notification notification) {
        return true;
    }
}



