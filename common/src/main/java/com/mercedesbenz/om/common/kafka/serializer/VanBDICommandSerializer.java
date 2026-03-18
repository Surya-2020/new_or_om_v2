package com.mercedesbenz.om.common.kafka.serializer;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.dto.bdi.OrderRequest;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.errors.SerializationException;
import org.apache.kafka.common.serialization.Serializer;

@Slf4j
public class VanBDICommandSerializer implements Serializer<OrderRequest> {

  @Override
  public byte[] serialize(String topic, OrderRequest data) {
    try {
      if (Objects.isNull(data)) {
        log.error("Null received at serializing");
        return null;
      }

      return new Gson()
          .toJson(data)
          .getBytes();
    } catch (Exception e) {
      log.error("Error when serializing OrderCreationRequest to byte[]: {}", e.getMessage());
      throw new SerializationException("Error when serializing OrderCreationRequest to byte[]");
    }
  }
}
