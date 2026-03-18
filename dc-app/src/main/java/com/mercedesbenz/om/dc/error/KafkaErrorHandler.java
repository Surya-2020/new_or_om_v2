package com.mercedesbenz.om.dc.error;

import java.util.Arrays;

import org.apache.kafka.clients.consumer.Consumer;
import org.springframework.kafka.listener.ConsumerAwareListenerErrorHandler;
import org.springframework.kafka.listener.ListenerExecutionFailedException;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Component 
@Slf4j
public class KafkaErrorHandler implements ConsumerAwareListenerErrorHandler{

	@Override
	public Object handleError(Message<?> message, ListenerExecutionFailedException exception, Consumer<?, ?> consumer) {
		log.error("Kafka Listener message payload : {}  and message headers : {}", message.getPayload() , message.getHeaders());
		log.error("Exception Stack: {}", Arrays.toString(exception.getStackTrace()));
		log.error("Exception message : {}", exception.getMessage());
		log.error("Consumer info : {}",consumer );
		return null;
	}

}
