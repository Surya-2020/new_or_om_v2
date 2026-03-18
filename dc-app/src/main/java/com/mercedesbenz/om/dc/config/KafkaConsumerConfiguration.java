package com.mercedesbenz.om.dc.config;

import static java.util.regex.Pattern.compile;
import static org.apache.commons.lang3.StringUtils.EMPTY;
import static com.mercedesbenz.om.common.util.OmConstants.COMMA;

import com.mercedesbenz.om.common.kafka.property.KafkaProperty;
import com.mercedesbenz.om.common.kafka.property.KafkaProperty.Consume;
import com.mercedesbenz.om.common.kafka.property.KafkaProperty.Consume.Cesar;
import com.mercedesbenz.om.common.kafka.property.KafkaProperty.Consume.Contingency;
import com.mercedesbenz.om.common.kafka.property.KafkaProperty.Consume.VanBDI;
import com.mercedesbenz.om.common.kafka.property.KafkaProperty.Consume.VanDc;
import com.mercedesbenz.om.dc.deserializer.CesarOrderReplicationDeserializer;
import com.mercedesbenz.om.dc.deserializer.CesarOrderResponseDeserializer;
import com.mercedesbenz.om.dc.deserializer.ContingencyDeserializer;
import com.mercedesbenz.om.dc.deserializer.VanBdiReplyDeserializer;
import com.mercedesbenz.om.dc.deserializer.VanDCReplicationDeserializer;
import com.mercedesbenz.om.dc.deserializer.VanDCReplyDeserializer;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.CommonClientConfigs;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.config.SslConfigs;
import org.apache.kafka.common.serialization.Deserializer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.DelegatingByTopicDeserializer;

@Configuration
@EnableKafka
@RequiredArgsConstructor
public class KafkaConsumerConfiguration {

  private static final String SSL = "SSL";
  private static final String PKCS12 = "PKCS12";

  @Value("${trust-store}")
  private String truststore;
  @Value("${trust-store-password}")
  private String truststorePw;
  @Value("${key-store}")
  private String keystore;
  @Value("${key-store-password}")
  private String keystorePw;
  private final KafkaProperty kafkaProperty;

  private final Map<String, Object> config = new HashMap<>();

  @Bean
  public ConsumerFactory<String, Object> consumerFactory(
      @Value("${spring.kafka.bootstrap-servers}") String server) {
    config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, server);
    config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);

    // enable SSL/TLS protocol
    config.put(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, SSL);

    // SSL/TLS truststore config
    config.put(SslConfigs.SSL_TRUSTSTORE_TYPE_CONFIG,
        PKCS12); // only if truststore was created with
    config.put(SslConfigs.SSL_TRUSTSTORE_PASSWORD_CONFIG, truststorePw);
    config.put(SslConfigs.SSL_TRUSTSTORE_LOCATION_CONFIG, truststore);
    config.put(SslConfigs.SSL_ENDPOINT_IDENTIFICATION_ALGORITHM_CONFIG,
        EMPTY); // when self-signed certificates

    // SSL/TLS client cert config
    config.put(SslConfigs.SSL_KEYSTORE_TYPE_CONFIG, PKCS12);
    config.put(SslConfigs.SSL_KEYSTORE_PASSWORD_CONFIG, keystorePw);
    config.put(SslConfigs.SSL_KEYSTORE_LOCATION_CONFIG, keystore);

    return new DefaultKafkaConsumerFactory<>(config, null,
        new DelegatingByTopicDeserializer(getDelegates(), new StringDeserializer()));
  }

  private Map<Pattern, Deserializer<?>> getDelegates() {
    Map<Pattern, Deserializer<?>> delegates = new HashMap<>();
    Consume consume = kafkaProperty.consume();
    VanDc vanDc = consume.vanDc();
    Cesar cesar = consume.cesar();
    Contingency contingency = consume.contingency();
    VanBDI vanBDI = consume.vanBdi();
    setDelegates(vanDc.globalReplicationTopic(),delegates,new VanDCReplicationDeserializer());
    setDelegates(vanBDI.replicationTopic(),delegates, new VanBdiReplyDeserializer());
    setDelegates(vanBDI.responseTopic(),delegates,new VanBdiReplyDeserializer());
    
    delegates.put(compile(vanDc.topic()), new VanDCReplyDeserializer());
    delegates.put(compile(contingency.dealDataTopic()), new ContingencyDeserializer());
    setDelegates(cesar.replicationTopic(),delegates, new CesarOrderReplicationDeserializer());
    setDelegates(cesar.responseTopic(), delegates,  new CesarOrderResponseDeserializer());
    return delegates;
  }


	private <T> void setDelegates(String topics, Map<Pattern, Deserializer<?>> delegates,
			Deserializer<T> deserializer) {
		if (topics.contains(COMMA)) {
			for (var topic : topics.split(COMMA)) {
				delegates.put(compile(topic), deserializer);
			}
		}else {
			delegates.put(compile(topics), deserializer);
		}
	}


@Bean
  public ConcurrentKafkaListenerContainerFactory<String, String> kafkaListener(
      ConsumerFactory<String, Object> consumerFactory) {
    ConcurrentKafkaListenerContainerFactory<String, String> factory = new ConcurrentKafkaListenerContainerFactory<>();
    factory.setConsumerFactory(consumerFactory);
    return factory;
  }
  
  
}
