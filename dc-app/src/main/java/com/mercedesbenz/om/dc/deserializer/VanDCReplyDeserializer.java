package com.mercedesbenz.om.dc.deserializer;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.dto.bdi.reply.BDIAFABData;
import java.util.Collections;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.Deserializer;

@Slf4j
public class VanDCReplyDeserializer implements Deserializer<List<BDIAFABData>> {

  @Override
  public List<BDIAFABData> deserialize(String s, byte[] bytes) {
    try {
      return Collections.singletonList(
          new Gson()
              .fromJson(
                  new String(bytes, UTF_8),
                  BDIAFABData.class));
    } catch (Exception e) {
      log.error("Something went wrong during the deserialization of the BDIAFABData: {}",
          e.getMessage());
      throw e;
    }
  }
}
