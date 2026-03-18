package com.mercedesbenz.om.rpa.container;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.rpa.script.TestLoggingHelper;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.Test;

class ContainerTest {

  @Test
  void should_createContainer() {
    // given when
    ScreenshotContainer result = Container.create();
    // then
    assertNotNull(result);
  }

  @Test
  void should_createStorage() {
    // given
    ScreenshotContainer container = Container.create();
    // when
    ScreenshotStorage result = container.getStorage(null, null);
    // then
    assertNotNull(result);
  }

  @Test
  void should_addScreenshot() {
    // given
    ScreenshotContainer container = Container.create();
    // when then
    assertDoesNotThrow(() -> container.addScreenshot("screenshot".getBytes()));
  }

  @Test
  void should_writeToZipAndStoreForSuccess() throws IOException {
    // given
    ScreenshotContainer container = Container.create();
    byte[] screenshot = "screenshot".getBytes();
    container.addScreenshot(screenshot);
    ScreenshotConfig property = mock(ScreenshotConfig.class);
    when(property.getEnabled()).thenReturn(true);
    when(property.createNameFormatter()).thenReturn(DateTimeFormatter.BASIC_ISO_DATE);
    Bucket bucket = mock(Bucket.class);
    when(property.createBucket()).thenReturn(bucket);
    String commissionNumber = "123";
    ScreenshotStorage storage = container.getStorage(property, commissionNumber);

    // when
    storage.writeToZipAndStore(true);

    // then
    verify(bucket).put(transformToExpectedResult(Collections.singletonList(screenshot)),
        "null/om/"+LocalDate.now().getYear()+"/success/" + getDateBasedPathPart() + "_123.zip");
  }


  @Test
  void should_writeToZipAndStoreForFailure() throws IOException {
    // given
    ScreenshotContainer container = Container.create();
    byte[] screenshot = "screenshot".getBytes();
    container.addScreenshot(screenshot);
    ScreenshotConfig property = mock(ScreenshotConfig.class);
    when(property.getEnabled()).thenReturn(true);
    when(property.createNameFormatter()).thenReturn(DateTimeFormatter.BASIC_ISO_DATE);
    Bucket bucket = mock(Bucket.class);
    when(property.createBucket()).thenReturn(bucket);
    String commissionNumber = "123";
    ScreenshotStorage storage = container.getStorage(property, commissionNumber);

    // when
    storage.writeToZipAndStore(false);

    // then
    verify(bucket).put(transformToExpectedResult(Collections.singletonList(screenshot)),
        "null/om/"+LocalDate.now().getYear()+"/fail/" + getDateBasedPathPart() + "_123.zip");
  }

  @Test
  void should_handleException_whenWriteToZipAndStoreForFailure() throws IOException {
    // given
    TestLoggingHelper testLoggingHelper = TestLoggingHelper.create(Container.class);
    ScreenshotContainer container = Container.create();
    byte[] screenshot = "screenshot".getBytes();
    container.addScreenshot(screenshot);
    ScreenshotConfig property = mock(ScreenshotConfig.class);
    when(property.getEnabled()).thenReturn(true);
    when(property.createNameFormatter()).thenReturn(DateTimeFormatter.BASIC_ISO_DATE);
    Bucket bucket = mock(Bucket.class);

    doThrow(RuntimeException.class).when(bucket)
                                   .put(any(), any());
    when(property.createBucket()).thenReturn(bucket);
    String commissionNumber = "123";
    ScreenshotStorage storage = container.getStorage(property, commissionNumber);

    // when
    storage.writeToZipAndStore(false);

    // then
    verify(bucket).put(transformToExpectedResult(Collections.singletonList(screenshot)),
        "null/om/"+LocalDate.now().getYear()+"/fail/" + getDateBasedPathPart() + "_123.zip");
    assertTrue(
        testLoggingHelper.contains("Could not upload zip to S3."));
  }

  private byte[] transformToExpectedResult(List<byte[]> screenshots) throws IOException {
    int name = 0;

    var baos = new ByteArrayOutputStream();
    var zos = new ZipOutputStream(baos);

    for (var input : screenshots) {
      var entry = new ZipEntry(++name + ".png");
      entry.setSize(input.length);
      zos.putNextEntry(entry);
      zos.write(input);
    }

    zos.closeEntry();
    zos.close();
    return baos.toByteArray();
  }

  private static String getDateBasedPathPart() {
    return DateTimeFormatter.BASIC_ISO_DATE.format(LocalDate.now());
  }
}
