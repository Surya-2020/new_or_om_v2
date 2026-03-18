package com.mercedesbenz.om.common.enumeration;

public enum QueueType {
  CREATION,
  AMENDMENT,
  ENHANCED_AMENDMENT,
  FULL_REPLICATION,
  STATUS_REPLICATION;

  public boolean isAmendment() {
    return this.equals(AMENDMENT) || this.equals(ENHANCED_AMENDMENT);
  }

  public boolean isStandardAmendment() {
    return this.equals(AMENDMENT);
  }

  public boolean isEnhancedAmendment() {
    return this.equals(ENHANCED_AMENDMENT);
  }

  public boolean isCreation() {
    return this.equals(CREATION);
  }
}
