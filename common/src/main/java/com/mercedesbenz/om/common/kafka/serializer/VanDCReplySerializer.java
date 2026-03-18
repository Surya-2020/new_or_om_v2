package com.mercedesbenz.om.common.kafka.serializer;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.dto.bdi.reply.BDIAFABData;
import java.util.Objects;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.errors.SerializationException;
import org.apache.kafka.common.serialization.Serializer;

@Data
@Slf4j
public class VanDCReplySerializer implements Serializer<BDIAFABData> {

  @Override
  public byte[] serialize(String topic, BDIAFABData data) {
    try {
      if (Objects.isNull(data)) {
        log.error("Null received at serializing");
        return null;
      }

      return new Gson()
          .toJson(data)
          .getBytes();
    } catch (Exception e) {
      log.error("Error when serializing BDIAFABData to byte[]: {}", e.getMessage());
      throw new SerializationException("Error when serializing BDIAFABData to byte[]");
    }
  }
}
