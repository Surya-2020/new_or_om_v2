package com.mercedesbenz.om.dc.deserializer;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import java.nio.charset.StandardCharsets;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.Deserializer;

@Slf4j
public class VanBdiReplyDeserializer implements Deserializer<VanDCDataDto> {

  private static final Gson GSON = new Gson();

  @Override
  public VanDCDataDto deserialize(String topic, byte[] data) {
    try {
      log.info("Into VanBdiReplicationDeserializer");
      String result = new String(data, UTF_8);
      log.info("VanBdi message deserialization result : {}", result);
      if (isNotBlank(result)) {
        return GSON.fromJson(new String(data, StandardCharsets.UTF_8), VanDCDataDto.class);
      }
    } catch (Exception e) {
      log.error("Error occurred while deserialization of VandBdi message: {}",
          e.getMessage());
    }

    return null;
  }
}
