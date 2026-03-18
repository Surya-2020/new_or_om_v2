package com.mercedesbenz.om.rpa.service;

import com.mercedesbenz.om.common.enumeration.QueueType;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import lombok.Getter;

@Getter
public enum JobType {
  CREATE(List.of(QueueType.CREATION)),
  AMEND(List.of(QueueType.AMENDMENT, QueueType.ENHANCED_AMENDMENT)),
  REPLICATE(List.of(QueueType.FULL_REPLICATION, QueueType.STATUS_REPLICATION)),
  ALL(Arrays.stream(QueueType.values())
            .toList()),
  NONE(Collections.emptyList());

  private final List<QueueType> queueTypes;

  JobType(List<QueueType> queueTypes) {
    this.queueTypes = queueTypes;
  }
}
