package com.mercedesbenz.om.common.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.dto.bdi.createorder.OrderCreationRequest;
import com.mercedesbenz.om.common.kafka.producer.BaseKafkaProducer;
import com.mercedesbenz.om.common.kafka.property.KafkaProperty;
import com.mercedesbenz.om.common.kafka.property.KafkaProperty.Produce;
import com.mercedesbenz.om.common.kafka.property.KafkaProperty.Produce.Som;
import java.util.Map;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VanBdiClientTest {

  @Mock
  private KafkaProperty kafkaProperty;
  @Mock
  private BaseKafkaProducer producer;
  @InjectMocks
  private VanBdiClient client;

  @Captor
  private ArgumentCaptor<Map<String, Object>> headersCaptor;

  @Test
  void should_sendRequest() {
    // given
    String messageKey = "messageKey";
    OrderCreationRequest orderCreationRequest = OrderCreationRequest.builder()
                                                                    .build();

    Produce produce = mock(Produce.class);
    when(kafkaProperty.produce()).thenReturn(produce);
    Som som = mock(Som.class);
    when(produce.som()).thenReturn(som);
    when(som.topic()).thenReturn("topic");
    when(producer.produce(any(), any(), any(), anyMap())).thenReturn(mock(RecordMetadata.class));
    // when
    client.sendRequest(messageKey, orderCreationRequest);

    // then
    verify(producer)
        .produce(eq(orderCreationRequest), eq("topic"), eq(messageKey), headersCaptor.capture());
    Map<String, Object> headersCaptorValue = headersCaptor.getValue();
    assertThat(headersCaptorValue
        .keySet()).containsExactlyInAnyOrder(
        "ce_specversion",
        "ce_datacontenttype",
        "ce_id",
        "ce_type",
        "ce_source",
        "ce_subject",
        "ce_time",
        "ce_dataschema"
    );
    assertThat(headersCaptorValue
        .values()).contains(
        "VanDC.order.created_SCHEMA_v1.0.json",
        messageKey,
        "OR",
        "VanDC.order.created/v1.0",
        "application/json",
        "1.0"
    );
  }
}
