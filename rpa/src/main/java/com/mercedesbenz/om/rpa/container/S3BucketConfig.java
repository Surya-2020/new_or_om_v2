package com.mercedesbenz.om.rpa.container;

public interface S3BucketConfig {

  String getAccessKey();

  String getSecretKey();

  String getBucketName();

  String getRegion();
}
