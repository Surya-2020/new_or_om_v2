package com.mercedesbenz.om.dc.consumer;

import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.dto.cesar.OrderResponse;
import com.mercedesbenz.om.dc.enumeration.CesarMessageType;
import com.mercedesbenz.om.dc.orchestrate.CesarMessageOrchestrator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.listener.ConsumerSeekAware;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public record CesarKafkaConsumer(CesarMessageOrchestrator cesarMessageOrchestrator) implements ConsumerSeekAware {

  @KafkaListener(groupId = "${app.kafka.consumer.groupId}", topics = {
      "#{'${kafka.consume.cesar.replication-topic}'.split(',')}"}, containerFactory = "kafkaListener", errorHandler = "kafkaErrorHandler")
  public void processReplicationData(@Payload OrderReplication message) {
    log.info("CesarReplication message received: {}", message);
    cesarMessageOrchestrator.orchestrateResponseAndReplication(CesarMessageType.REPLICATION ,message,null);

  }

  @KafkaListener(groupId = "${app.kafka.consumer.groupId}", topics = {
      "#{'${kafka.consume.cesar.response-topic}'.split(',')}"}, containerFactory = "kafkaListener", errorHandler = "kafkaErrorHandler")
  public void processResponseData(@Payload OrderResponse message) {
    log.info("CesarResponse message received: {}", message);
    cesarMessageOrchestrator.orchestrateResponseAndReplication(CesarMessageType.RESPONSE ,null,message);
  }

}
