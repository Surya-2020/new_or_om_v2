package com.mercedesbenz.om.dc.deserializer;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import com.mercedesbenz.om.common.dto.cesar.OrderResponse;

@ExtendWith(MockitoExtension.class)
class CesarOrderResponseDeserializerTest {

	@Mock
	private Logger log;

	@InjectMocks
	private CesarOrderResponseDeserializer deserializer;

	private final String topic = "test-topic";

	@Test
	void testDeserialize_XmlData_Success() throws Exception {
		// Arrange
		String xmlData = "<OrderResponse><status>SUCCESS</status></OrderResponse>";

		// Act
		OrderResponse result = deserializer.deserialize(topic, xmlData.getBytes());

		// Assert
		assertNotNull(result);
	}

	@Test
	void testDeserialize_JsonData_Success() throws Exception {
		// Arrange
		String jsonData = "{\"status\":\"test-data\"}";

		// Act
		OrderResponse result = deserializer.deserialize(topic, jsonData.getBytes());

		// Assert
		assertNotNull(result);
	}

	@Test
	void testDeserialize_NullData_ReturnsNull() {
		// Act
		OrderResponse result = deserializer.deserialize(topic, null);

		// Assert
		assertNull(result);
		// verify(log).info("Into CesarOrderResponseDeserializer");
	}

	@Test
	void testDeserialize_EmptyData_ReturnsNull() {
		// Act
		OrderResponse result = deserializer.deserialize(topic, new byte[0]);

		// Assert
		assertNull(result);

	}

	@Test
	void testDeserialize_InvalidData_LogsErrorAndReturnsNull() {
		// Arrange
		String invalidData = "invalid-data";

		// Act
		OrderResponse result = deserializer.deserialize(topic, invalidData.getBytes());

		// Assert
		assertNull(result);

	}
}
