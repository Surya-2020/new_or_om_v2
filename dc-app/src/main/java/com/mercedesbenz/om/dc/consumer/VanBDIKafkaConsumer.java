package com.mercedesbenz.om.dc.consumer;

import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.dc.enumeration.VanBdiMessageType;
import com.mercedesbenz.om.dc.orchestrate.KafkaMessageOrchestrator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.listener.ConsumerSeekAware;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public record VanBDIKafkaConsumer(KafkaMessageOrchestrator kafkaMessageOrchestrator) implements ConsumerSeekAware {

  @KafkaListener(groupId = "${app.kafka.consumer.groupId}", topics = {
      "#{'${kafka.consume.van-bdi.replication-topic}'.split(',')}" 
     }, containerFactory = "kafkaListener", errorHandler = "kafkaErrorHandler")
  public void processReplicationFromVanBdi(@Payload VanDCDataDto replicationMessage,
      @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
    replicationMessage.setSource(topic);
    log.info("VanBdi replication message received : {}, topic: {}", replicationMessage, topic);
    kafkaMessageOrchestrator.orchestrateResponseAndReplication(VanBdiMessageType.REPLICATION, replicationMessage);
  }

  @KafkaListener(groupId = "${app.kafka.consumer.groupId}", topics = {
      "#{'${kafka.consume.van-bdi.response-topic}'.split(',')}" 
	 }, containerFactory = "kafkaListener", errorHandler = "kafkaErrorHandler")
  public void processResponseFromVanBdi(@Payload VanDCDataDto responseMessage,
      @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
    log.info("VanBdi response message received : {}, topic: {}", responseMessage, topic);
    responseMessage.setSource(topic);
    kafkaMessageOrchestrator.orchestrateResponseAndReplication(VanBdiMessageType.RESPONSE, responseMessage);
  }

}
