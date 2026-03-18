package com.mercedesbenz.om.common.kafka.serializer;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.dto.contingency.ContingencyReplyDto;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.errors.SerializationException;
import org.apache.kafka.common.serialization.Serializer;

@Slf4j
public class ContingencyReplySerializer implements Serializer<ContingencyReplyDto> {

  @Override
  public byte[] serialize(String topic, ContingencyReplyDto data) {
    try {
      if (Objects.isNull(data)) {
        log.error("Null received at serializing");
        return null;
      }

      return new Gson()
          .toJson(data)
          .getBytes();
    } catch (Exception e) {
      log.error("Error when serializing ContingencyDto to byte[]: {}", e.getMessage());
      throw new SerializationException("Error when serializing ContingencyDto to byte[]");
    }
  }
}
