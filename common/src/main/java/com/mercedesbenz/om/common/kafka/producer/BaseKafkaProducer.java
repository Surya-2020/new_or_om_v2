package com.mercedesbenz.om.common.kafka.producer;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public record BaseKafkaProducer(KafkaTemplate<String, Object> template) {

  public <T> RecordMetadata produce(T data, String topicName, String messageKey,
      Map<String, Object> headers) {
    ProducerRecord<String, Object> producerRecord = new ProducerRecord<>(
        topicName,
        null,
        messageKey,
        data,
        Optional.ofNullable(headers)
                .stream()
                .map(Map::entrySet)
                .flatMap(Collection::stream)
                .map(entry -> new RecordHeader(
                    entry.getKey(),
                    entry.getValue()
                         .toString()
                         .getBytes(UTF_8)))
                .collect(Collectors.toList()));
    try {
      var sendResult = template.send(producerRecord);
      var metadata = sendResult.get()
                               .getRecordMetadata();
      log.info(
          "Message sent successfully. Topic: {}, Partition: {}, Offset: {}",
          metadata.topic(), metadata.partition(), metadata.offset());
      return metadata;
    } 
    catch(InterruptedException e) {
      log.error("Error producing message to topic {}: {}", topicName, e.getMessage(), e);
      log.error("Stack trace {}",Arrays.toString(e.getStackTrace()));
  	  Thread.currentThread().interrupt();
    }
    catch (Exception e) {      
      log.error("Error producing message to topic {}: {}", topicName, e.getMessage(), e);
      log.error("Stack trace {}",Arrays.toString(e.getStackTrace()));
    }

    return null;
  }
}

