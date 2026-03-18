package com.mercedesbenz.om.dc.deserializer;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mercedesbenz.om.common.dto.contingency.ContingencyDto;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.Deserializer;

import java.util.ArrayList;
import java.util.List;

@Slf4j
public class ContingencyDeserializer implements Deserializer<List<ContingencyDto>> {

    @Override
    public List<ContingencyDto> deserialize(String s, byte[] bytes) {
        List<ContingencyDto> list = new ArrayList<>();
        try {
            ObjectMapper mapper = new ObjectMapper();
            ContingencyDto dto = mapper.readValue(new String(bytes, UTF_8), ContingencyDto.class);
            list.add(dto);
        } catch (Exception e) {
            log.error("Something went wrong during the deserialization of the ContingencyDto: {}",
                    e.getMessage());
        }
        return list;
    }
}
