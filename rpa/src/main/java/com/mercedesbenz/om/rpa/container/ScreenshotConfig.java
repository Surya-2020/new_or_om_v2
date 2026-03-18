package com.mercedesbenz.om.rpa.container;

import java.time.format.DateTimeFormatter;


public interface ScreenshotConfig {

  String getPath();

  String getNameFormat();

  Boolean getEnabled();

  S3BucketConfig getS3bucket();

  default ScreenshotBucket createBucket() {
    return Bucket.create(getS3bucket());
  }

  default DateTimeFormatter createNameFormatter() {
    return DateTimeFormatter.ofPattern(getNameFormat());
  }
}
