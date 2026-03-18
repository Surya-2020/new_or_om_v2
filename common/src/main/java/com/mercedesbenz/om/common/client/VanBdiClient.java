package com.mercedesbenz.om.common.client;

import static com.mercedesbenz.om.common.client.VanBdiHeaderFactory.getAmendmentHeadersFor;
import static com.mercedesbenz.om.common.client.VanBdiHeaderFactory.getCreationHeadersFor;

import com.mercedesbenz.om.common.dto.bdi.amendment.OrderAmendmentRequest;
import com.mercedesbenz.om.common.dto.bdi.createorder.OrderCreationRequest;
import com.mercedesbenz.om.common.kafka.producer.BaseKafkaProducer;
import com.mercedesbenz.om.common.kafka.property.KafkaProperty;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class VanBdiClient {

  private final KafkaProperty kafkaProperty;
  private final BaseKafkaProducer producer;

  public RecordMetadata sendRequest(String messageKey, OrderCreationRequest request) {
    Map<String, Object> headers = getCreationHeadersFor(messageKey);
    var recordMetadata=producer.produce(request, getTopic(), messageKey, headers);
    Optional.ofNullable(recordMetadata)
            .ifPresent(VanBdiClient::logSuccess);
    return recordMetadata;
  }

  public RecordMetadata sendRequest(String messageKey, OrderAmendmentRequest request) {
    Map<String, Object> headers = getAmendmentHeadersFor(messageKey);
    var recordMetadata=producer.produce(request, getTopic(), messageKey, headers);
    Optional.ofNullable(recordMetadata)
            .ifPresent(VanBdiClient::logSuccess);
    return recordMetadata;
  }

  private static void logSuccess(RecordMetadata metadata) {
    log.info("VanBdi message sent successfully");
  }

  private String getTopic() {
    return kafkaProperty.produce()
                        .som()
                        .topic();
  }

}
