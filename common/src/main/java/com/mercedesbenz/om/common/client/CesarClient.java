package com.mercedesbenz.om.common.client;

import java.util.Map;
import java.util.Optional;

import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.stereotype.Service;

import com.mercedesbenz.om.common.dto.OrderRequestDto;
import com.mercedesbenz.om.common.kafka.producer.BaseKafkaProducer;
import com.mercedesbenz.om.common.kafka.property.KafkaProperty;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CesarClient {

	private final KafkaProperty kafkaProperty;
	private final BaseKafkaProducer producer;

	public RecordMetadata sendRequest(OrderRequestDto request) {
		var metadataRecord=producer.produce(request, getTopic(), null, Map.of());
		Optional.ofNullable(metadataRecord)
		.ifPresent(CesarClient::logSuccess);
		return metadataRecord;
	}

	private String getTopic() {
		return kafkaProperty.produce().cesar().topic();
	}

	private static void logSuccess(RecordMetadata metadata) {
		log.info("Cesar message sent successfully");
	}

}
