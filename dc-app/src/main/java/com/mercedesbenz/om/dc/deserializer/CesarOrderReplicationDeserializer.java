package com.mercedesbenz.om.dc.deserializer;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.apache.commons.lang3.StringUtils.isNotBlank;
import static com.mercedesbenz.om.common.util.OmConstants.ANGULAR_BRACKET;
import org.apache.kafka.common.serialization.Deserializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mercedesbenz.om.common.dto.cesar.OrderReplication;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CesarOrderReplicationDeserializer implements Deserializer<OrderReplication> {

	@Override
	public OrderReplication deserialize(String topic, byte[] data) {
		try {
			log.info("Into CesarOrderReplicationDeserializer");
			String result = new String(data, UTF_8);
			log.info("OrderReplication Result : {}",result);
			if (isNotBlank(result)) {
				ObjectMapper mapper = result.startsWith(ANGULAR_BRACKET) ? new XmlMapper() : new ObjectMapper();
				mapper.registerModule(new JavaTimeModule());
				return mapper.readValue(result, OrderReplication.class);
			}
		} catch (Exception e) {
			log.error("Error occured while deserialization of the OrderReplication: {}", e.getMessage());
		}

		return null;
	}

}
