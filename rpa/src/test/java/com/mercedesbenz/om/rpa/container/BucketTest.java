package com.mercedesbenz.om.rpa.container;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.rpa.property.RpaProperty.S3Bucket;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

class BucketTest {

  @Test
  void should_createBucket() {
    // given
    S3BucketConfig property = mock(S3BucketConfig.class);
    when(property.getBucketName()).thenReturn("bucketName");
    when(property.getRegion()).thenReturn("DE");
    when(property.getAccessKey()).thenReturn("accessKey");
    when(property.getSecretKey()).thenReturn("secretKey");

    // when
    Bucket result = Bucket.create(property);
    // then
    assertNotNull(result);
    verify(property).getBucketName();
    verify(property).getRegion();
    verify(property).getAccessKey();
    verify(property).getSecretKey();
  }

  @Test
  void should_createEmptyBucket_whenErrorOccurs() {
    // given
    S3BucketConfig property = new S3Bucket();
    // when
    Bucket result = Bucket.create(property);
    // then
    assertNotNull(result);
  }

  @Test
  void should_putInBucket() {
    // given
    S3Client s3Client = mock(S3Client.class);
    String bucketName = "bucketName";
    Bucket bucket = new Bucket(s3Client, bucketName);
    String name = "name";
    byte[] bytes = name.getBytes();
    // when
    bucket.put(bytes, name);
    // then
    verify(s3Client).putObject(any(PutObjectRequest.class), any(RequestBody.class));
  }

  @Test
  void should_handleException_whenItOccursDuringPutInBucket() {
    // given
    S3Client s3Client = mock(S3Client.class);
    String bucketName = "bucketName";
    Bucket bucket = new Bucket(s3Client, bucketName);
    String name = "name";
    byte[] bytes = name.getBytes();
    when(s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
        .thenThrow(SdkClientException.class);
    // when
    assertThrows(SdkClientException.class, () -> bucket.put(bytes, name));

    // then
    verify(s3Client).putObject(any(PutObjectRequest.class), any(RequestBody.class));
  }
}
