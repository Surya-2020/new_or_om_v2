package com.mercedesbenz.om.dc.api;

import static org.mockito.Mockito.verify;

import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.dc.consumer.VanDCKafkaConsumer;
import com.mercedesbenz.om.dc.service.impl.VandcReplicationServiceImpl;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VanDCKafkaConsumerTest {


  @Mock
  private VandcReplicationServiceImpl replicationService;
  @InjectMocks
  private VanDCKafkaConsumer vanDCKafkaConsumer;

  @Test
  void shouldConsume() {
    // given
    List<VanDCDataDto> input = Collections.emptyList();
    // when
    vanDCKafkaConsumer.process(input, "topic");
    // then
    verify(replicationService).replicate(input);
  }

}
