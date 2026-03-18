package com.mercedesbenz.om.dc.consumer;

import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.dc.service.ContingencyDCService;
import com.mercedesbenz.om.dc.service.impl.VandcReplicationServiceImpl;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.listener.ConsumerSeekAware;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public record VanDCKafkaConsumer(VandcReplicationServiceImpl replicationService,
                                 ContingencyDCService contingencyDCService)
    implements ConsumerSeekAware {

  private static final String COMMA_DELIMITER = ",";

  private static String getCommissionNumbers(List<VanDCDataDto> message) {
    return CollectionUtils.emptyIfNull(message)
                          .stream()
                          .map(VanDCDataDto::getCommissionNumber)
                          .collect(Collectors.joining(COMMA_DELIMITER));
  }

//  @KafkaListener(groupId = "${app.kafka.consumer.groupId}",
//          topics = {"#{'${reply.vandc.topic}'.split(',')}"},
//          containerFactory = "kafkaListener")
//  public void processBDI(@Payload List<BDIAFABData> message, @Headers Map<String, Object> headers) {
//    bdiService.processBDIMessage(message, headers);
//  }

  /*@Override
  public void onPartitionsAssigned(Map<TopicPartition, Long> assignments, ConsumerSeekCallback callback) {
      assignments.keySet().forEach(partition -> callback.seekToBeginning(assignments.keySet()));
  }*/

  @KafkaListener(groupId = "${app.kafka.consumer.groupId}",
      topics = {"#{'${kafka.consume.van-dc.global-replication-topic}'.split(',')}"},
      containerFactory = "kafkaListener")
  public void process(@Payload List<VanDCDataDto> message,
      @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
    log.info("Number of vandc data messages:{}", message.size());
    log.info("Received commission numbers:{}", getCommissionNumbers(message));
    message.forEach(vanDCDataDto -> vanDCDataDto.setSource(topic));
    replicationService.replicate(message);
  }

}
