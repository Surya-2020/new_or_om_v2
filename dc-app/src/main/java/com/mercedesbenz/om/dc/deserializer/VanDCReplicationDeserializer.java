package com.mercedesbenz.om.dc.deserializer;

import com.google.gson.Gson;
import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.common.serialization.Deserializer;

//TODO add tests
@Slf4j
public class VanDCReplicationDeserializer implements Deserializer<List<VanDCDataDto>> {

  private static final Gson GSON = new Gson();

  @Override
  public List<VanDCDataDto> deserialize(String s, byte[] bytes) {
    VanDCDataDto data;
    List<VanDCDataDto> list = new ArrayList<>();
    String afabDataString = StringUtils.EMPTY;
    try {
      afabDataString = new String(bytes, StandardCharsets.UTF_8);
      data = GSON.fromJson(afabDataString, VanDCDataDto.class);
      list.add(data);
    } catch (Exception e) {
      log.info(afabDataString);
      log.error("Something went wrong during the deserialization of the AFABData: {}",
          e.getMessage());
    }
    return list;
  }


}
