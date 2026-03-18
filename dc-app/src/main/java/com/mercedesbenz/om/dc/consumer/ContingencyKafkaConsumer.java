package com.mercedesbenz.om.dc.consumer;

import com.mercedesbenz.om.common.dto.contingency.ContingencyDto;
import com.mercedesbenz.om.dc.service.ContingencyDCService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.listener.ConsumerSeekAware;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public record ContingencyKafkaConsumer(ContingencyDCService contingencyDCService)
    implements ConsumerSeekAware {

  @KafkaListener(groupId = "${app.kafka.consumer.groupId}",
      topics = {"#{'${kafka.consume.contingency.deal-data-topic}'.split(',')}"},
      containerFactory = "kafkaListener")
  public void processContingencyData(@Payload List<ContingencyDto> message) {
    log.info("Contingency message received: {}", message);
    contingencyDCService.process(message);
  }
}
