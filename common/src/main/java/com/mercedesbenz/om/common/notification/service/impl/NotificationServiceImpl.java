package com.mercedesbenz.om.common.notification.service.impl;

import com.mercedesbenz.om.common.dto.email.Notification;
import com.mercedesbenz.om.common.notification.event.NotificationEvent;
import com.mercedesbenz.om.common.notification.provider.EmailDataProvider;
import com.mercedesbenz.om.common.notification.resolver.EmailBodyResolver;
import com.mercedesbenz.om.common.notification.sender.EmailSenderService;
import com.mercedesbenz.om.common.notification.service.NotificationService;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public record NotificationServiceImpl(EmailSenderService sender,
                                      EmailBodyResolver emailBodyResolver,
                                      List<EmailDataProvider<? extends NotificationEvent>> notificationDataProviders
) implements NotificationService {

  @Override
  public <T extends NotificationEvent> void sendNotification(T notificationEvent) {
    log.info("Sending notifications of type: {} ", notificationEvent.getEmailType());

    createNotification(notificationEvent).stream()
                                         .filter(sender::isApplicableTo)
                                         .forEach(sender::send);
  }

  private <T extends NotificationEvent> List<Notification> createNotification(T notificationEvent) {
    log.info("Creating notification...");

    var provider = getEmailDataProvider(notificationEvent);
    Objects.requireNonNull(provider);

    var templateData = provider.provideTemplateData(notificationEvent);

    return templateData.stream()
                       .map(template -> Notification.builder()
                                                    .recipient(
                                                        template.getRecipient())
                                                    .bcc(template.getBcc())
                                                    .attachments(
                                                        template.getAttachments())
                                                    .subject(
                                                        StringSubstitutor.replace(
                                                            notificationEvent.getEmailType()
                                                                             .getSubject(),
                                                            template.getData()))
                                                    .body(emailBodyResolver.resolve(
                                                        notificationEvent.getEmailType(),
                                                        template.getData()))
                                                    .emailGroup(
                                                        notificationEvent.getEmailType()
                                                                         .getEmailGroup())
                                                    .build())
                       .collect(Collectors.toList());
  }

  private <T extends NotificationEvent> EmailDataProvider<T> getEmailDataProvider(
      T notificationEvent) {
    for (EmailDataProvider provider : notificationDataProviders) {
      if (provider.isApplicableTo(notificationEvent)) {
        return provider;
      }
    }

    return null;
  }
}
