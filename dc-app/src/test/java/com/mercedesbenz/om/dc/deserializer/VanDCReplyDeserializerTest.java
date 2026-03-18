package com.mercedesbenz.om.dc.deserializer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import com.mercedesbenz.om.common.dto.bdi.reply.BDIAFABData;

@ExtendWith(MockitoExtension.class)
class VanDCReplyDeserializerTest {

	@Mock
	private Logger log;

	@InjectMocks
	private VanDCReplyDeserializer deserializer;

	private final String topic = "test-topic";

	@Test
	void testDeserialize_ValidData_ReturnsListWithOneItem() {
		// Arrange
		String jsonData = "{\"id\":\"123\",\"status\":\"COMPLETED\"}";

		// Act
		List<BDIAFABData> result = deserializer.deserialize(topic, jsonData.getBytes());

		// Assert
		assertNotNull(result);
		assertEquals(1, result.size());

	}

	@Test
	void testDeserialize_InvalidData_ThrowsException() {
		// Arrange
		String invalidData = "invalid-data";

		// Act & Assert
		assertThrows(Exception.class, () -> deserializer.deserialize(topic, invalidData.getBytes()));

	}
}