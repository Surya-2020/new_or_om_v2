package com.mercedesbenz.om.rpa.container;

import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.exception.SdkServiceException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Slf4j
class Bucket implements ScreenshotBucket {

  private S3Client s3client;
  private String bucketName;

  Bucket(S3Client s3client, String bucketName) {
    this.s3client = s3client;
    this.bucketName = bucketName;
  }

  private Bucket() {
  }

  public static Bucket create(S3BucketConfig property) {
    try {
      return new Bucket(getS3client(property), property.getBucketName());
    } catch (Exception e) {
      log.error("Could not connect to S3");
      return new Bucket();
    }
  }

  private static S3Client getS3client(S3BucketConfig property) {
    Region region = Region.of(property.getRegion());
    StaticCredentialsProvider awsCredentialsProvider = getAwsCredentialsProvider(property);
    return S3Client.builder()
                   .region(region)
                   .credentialsProvider(awsCredentialsProvider)
                   .build();
  }

  private static StaticCredentialsProvider getAwsCredentialsProvider(S3BucketConfig property) {
    return StaticCredentialsProvider.create(getCredentials(property));
  }

  private static AwsBasicCredentials getCredentials(S3BucketConfig property) {
    return AwsBasicCredentials.create(property.getAccessKey(), property.getSecretKey());
  }

  @Override
  public void put(byte[] bytes, String name) {
    try {
      PutObjectRequest objectRequest = getPutObjectRequestFor(name);
      s3client.putObject(objectRequest, RequestBody.fromBytes(bytes));
    } catch (SdkClientException | SdkServiceException e) {
      log.error("Could not put object to S3, exception {}", e.getMessage());
      s3client.close();
      throw e;
    }
  }

  private PutObjectRequest getPutObjectRequestFor(String name) {
    return PutObjectRequest.builder()
                           .bucket(bucketName)
                           .key(name)
                           .build();
  }
}
