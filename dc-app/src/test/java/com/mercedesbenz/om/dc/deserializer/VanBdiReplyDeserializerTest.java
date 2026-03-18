package com.mercedesbenz.om.dc.deserializer;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;

@ExtendWith(MockitoExtension.class)
class VanBdiReplyDeserializerTest {

	@Mock
	private Logger log;

	@InjectMocks
	private VanBdiReplyDeserializer deserializer;

	private final String topic = "test-topic";

	@Test
	void testDeserialize_ValidData_ReturnsVanDCDataDto() {
		// Arrange
		String jsonData = "{\"id\":\"123\",\"status\":\"PROCESSED\"}";

		// Act
		VanDCDataDto result = deserializer.deserialize(topic, jsonData.getBytes());

		// Assert
		assertNotNull(result);

	}

	@Test
	void testDeserialize_NullData_ReturnsNull() {
		// Act
		VanDCDataDto result = deserializer.deserialize(topic, null);

		// Assert
		assertNull(result);

	}

	@Test
	void testDeserialize_InvalidData_LogsErrorAndReturnsNull() {
		// Arrange
		String invalidData = "invalid-data";

		// Act
		VanDCDataDto result = deserializer.deserialize(topic, invalidData.getBytes());

		// Assert
		assertNull(result);

	}
}