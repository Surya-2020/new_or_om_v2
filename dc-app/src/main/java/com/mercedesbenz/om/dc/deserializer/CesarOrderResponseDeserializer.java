package com.mercedesbenz.om.dc.deserializer;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.apache.commons.lang3.StringUtils.isNotBlank;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mercedesbenz.om.common.dto.cesar.OrderResponse;
import static com.mercedesbenz.om.common.util.OmConstants.ANGULAR_BRACKET;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.Deserializer;

@Slf4j
public class CesarOrderResponseDeserializer implements Deserializer<OrderResponse> {

	@Override
	public OrderResponse deserialize(String topic, byte[] data) {
		try {
			log.info("Into CesarOrderResponseDeserializer");
			String result = new String(data, UTF_8);
			log.info("OrderResponse Result : {}",result);
			if (isNotBlank(result)) {
				ObjectMapper mapper = result.startsWith(ANGULAR_BRACKET) ? new XmlMapper() : new ObjectMapper();
				mapper.registerModule(new JavaTimeModule());
				return mapper.readValue(result, OrderResponse.class);
			}
		} catch (Exception e) {
			log.error("Error occured while deserialization of the OrderResponse: {}", e.getMessage());
		}

		return null;
	}
}
