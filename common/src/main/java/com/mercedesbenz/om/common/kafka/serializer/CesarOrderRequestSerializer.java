package com.mercedesbenz.om.common.kafka.serializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mercedesbenz.om.common.dto.OrderRequestDto;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.errors.SerializationException;
import org.apache.kafka.common.serialization.Serializer;

@Slf4j
public class CesarOrderRequestSerializer implements Serializer<OrderRequestDto> {

	@Override
	public byte[] serialize(String topic, OrderRequestDto data) {
		try {
			if (Objects.isNull(data)) {
				log.error("Null received at serializing");
				return null;
			}

			ObjectMapper mapper = new JsonMapper();
			mapper.registerModule(new JavaTimeModule());
			mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            return mapper.writeValueAsBytes(data);
            
		} catch (Exception e) {
			log.error("Error when serializing OrderRequestDto to byte[]: {}", e.getMessage());
			throw new SerializationException("Error when serializing OrderRequestDto to byte[]");
		}
	}
}
