package com.mercedesbenz.om.common.kafka.config;

import static java.util.Map.of;
import static java.util.regex.Pattern.compile;
import static org.apache.commons.lang3.StringUtils.EMPTY;

import com.mercedesbenz.om.common.kafka.property.KafkaProperty;
import com.mercedesbenz.om.common.kafka.serializer.CesarOrderRequestSerializer;
import com.mercedesbenz.om.common.kafka.serializer.ContingencyReplySerializer;
import com.mercedesbenz.om.common.kafka.serializer.VanBDICommandSerializer;
import com.mercedesbenz.om.common.kafka.serializer.VanDCReplySerializer;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.CommonClientConfigs;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.config.SslConfigs;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.DelegatingByTopicSerializer;

@Configuration
@RequiredArgsConstructor
public class KafkaProducerConfiguration {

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
  public ProducerFactory<String, Object> producerFactory(
      @Value("${spring.kafka.bootstrap-servers}") String server) {
    config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, server);
    config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
//    config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, VanDCReplySerializer.class);
    config.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, false);
    //config.put(ProducerConfig.CLIENT_ID_CONFIG, "bbm-or-int.group");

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
    return new DefaultKafkaProducerFactory<>(config, null,
        new DelegatingByTopicSerializer(
            of(
                compile(kafkaProperty.produce()
                                     .vanDc()
                                     .topic501()), new VanDCReplySerializer(),
                compile(kafkaProperty.produce()
                                     .vanDc()
                                     .topic507()), new VanDCReplySerializer(),
                compile(kafkaProperty.produce()
                                     .som()
                                     .topic()), new VanBDICommandSerializer(),
                compile(kafkaProperty.produce()
                                     .contingency()
                                     .topic()), new ContingencyReplySerializer(),
                compile(kafkaProperty.produce()
                                     .cesar()
                                     .topic()), new CesarOrderRequestSerializer()
            ),
            new StringSerializer()));
  }

  @Bean
  public KafkaTemplate<String, Object> kafkaTemplate(
      ProducerFactory<String, Object> producerFactory) {
    return new KafkaTemplate<>(producerFactory);
  }


}
