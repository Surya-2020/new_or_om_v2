package com.mercedesbenz.om.rpa.service;

import com.mercedesbenz.om.common.enumeration.QueueType;
import com.mercedesbenz.om.rpa.property.JobProperty;
import java.util.List;


public enum JobName {
  CREATE_ALPHA(JobType.CREATE, JobType.ALL),
  CREATE_BETA(JobType.CREATE, JobType.NONE),
  AMEND_ALPHA(JobType.AMEND, JobType.NONE),
  AMEND_BETA(JobType.AMEND, JobType.ALL),
  REPLICATE_ALPHA(JobType.REPLICATE, JobType.NONE),
  REPLICATE_BETA(JobType.REPLICATE, JobType.NONE);

  private final JobType mainProcessingType;
  private final JobType secondaryProcessingType;

  JobName(JobType mainProcessingType, JobType secondaryProcessingType) {
    this.mainProcessingType = mainProcessingType;
    this.secondaryProcessingType = secondaryProcessingType;
  }

  private List<QueueType> getMainQueueTypes() {
    return this.mainProcessingType.getQueueTypes();
  }

  private List<QueueType> getSecondaryQueueTypes() {
    return this.secondaryProcessingType.getQueueTypes();
  }

  public List<Integer> getOrdinalMainQueueTypes() {
    return this.getMainQueueTypes()
               .stream()
               .map(Enum::ordinal)
               .toList();
  }

  public List<Integer> getOrdinalSecondaryQueueTypes() {
    return this.getSecondaryQueueTypes()
               .stream()
               .map(Enum::ordinal)
               .toList();
  }

  public boolean isActive(JobProperty jobProperty) {
    return jobProperty.isJobActiveFor(this);
  }

}
