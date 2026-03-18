package com.mercedesbenz.om.dc.deserializer;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mercedesbenz.om.common.dto.cesar.OrderReplication;

@ExtendWith(MockitoExtension.class)
class CesarOrderReplicationDeserializerTest {

	@InjectMocks
	private CesarOrderReplicationDeserializer deserializer;

	private final String topic = "test-topic";

	@Test
	void testDeserialize_XmlData_Success() throws Exception {
		// Arrange
		String xmlData = "<OrderReplication><orderId>123</orderId></OrderReplication>";

		// Act
		OrderReplication result = deserializer.deserialize(topic, xmlData.getBytes());

		// Assert
		assertNotNull(result);
	}

	@Test
	void testDeserialize_JsonData_Success() throws Exception {
		// Arrange
		String jsonData = "{\"orderId\":\"123\"}";

		// Act
		OrderReplication result = deserializer.deserialize(topic, jsonData.getBytes());

		// Assert
		assertNotNull(result);

	}

	@Test
	void testDeserialize_NullData_ReturnsNull() {
		// Act
		OrderReplication result = deserializer.deserialize(topic, null);

		// Assert
		assertNull(result);

	}

	@Test
	void testDeserialize_EmptyData_ReturnsNull() {
		// Arrange
		byte[] emptyData = new byte[0];

		// Act
		OrderReplication result = deserializer.deserialize(topic, emptyData);

		// Assert
		assertNull(result);

	}

	@Test
	void testDeserialize_InvalidData_LogsErrorAndReturnsNull() {
		// Arrange
		String invalidData = "invalid-data";

		// Act
		OrderReplication result = deserializer.deserialize(topic, invalidData.getBytes());

		// Assert
		assertNull(result);
	}
}
