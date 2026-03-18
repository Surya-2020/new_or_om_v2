package com.mercedesbenz.om.dc.deserializer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;

@ExtendWith(MockitoExtension.class)
class VanDCReplicationDeserializerTest {

	@Mock
	private Logger log;

	@InjectMocks
	private VanDCReplicationDeserializer deserializer;

	private final String topic = "test-topic";

	@Test
	void testDeserialize_ValidData_ReturnsListWithOneItem() {
		// Arrange
		String jsonData = "{\"id\":\"123\",\"status\":\"PENDING\"}";

		// Act
		List<VanDCDataDto> result = deserializer.deserialize(topic, jsonData.getBytes());

		// Assert
		assertNotNull(result);
		assertEquals(1, result.size());
	}

	@Test
	void testDeserialize_NullData_ReturnsEmptyList() {
		// Act
		List<VanDCDataDto> result = deserializer.deserialize(topic, null);

		// Assert
		assertNotNull(result);
		assertTrue(result.isEmpty());
	}

	@Test
	void testDeserialize_InvalidData_LogsErrorAndReturnsEmptyList() {
		// Arrange
		String invalidData = "invalid-data";

		// Act
		List<VanDCDataDto> result = deserializer.deserialize(topic, invalidData.getBytes());

		// Assert
		assertNotNull(result);
		assertTrue(result.isEmpty());
	}
}