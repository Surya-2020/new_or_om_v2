package com.mercedesbenz.om.common.kafka.property;

import org.springframework.boot.context.properties.ConfigurationProperties;


@ConfigurationProperties(prefix = "kafka")
public record KafkaProperty(
    Produce produce,
    Consume consume
) {

  public record Produce(
      Contingency contingency,
      VanDc vanDc,
      Som som,
      Cesar cesar
  ) {

    public record Contingency(
        String topic
    ) {

    }

    public record VanDc(
        String topic501,
        String topic507
    ) {

    }

    public record Som(
        String topic
    ) {

    }

    public record Cesar(
        String topic
    ) {

    }
  }

  public record Consume(
      VanDc vanDc,
      Contingency contingency,
      Cesar cesar,
      VanBDI vanBdi
  ) {

    public record VanDc(
        String globalReplicationTopic,
        String globalReplicationTopic1,
        String globalReplicationTopic2,
        String topic
    ) {

    }

    public record Contingency(
        String dealDataTopic
    ) {

    }

    public record Cesar(
        String replicationTopic,
        String responseTopic
    ) {

    }

    public record VanBDI(
    	String replicationTopic,
    	String responseTopic
    ) {

    }

  }

}
