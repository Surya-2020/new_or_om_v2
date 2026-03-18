package com.mercedesbenz.om.rpa.container;

import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class Container implements ScreenshotContainer, ScreenshotStorage {

  private static final String FORWARD_SLASH = "/";
  private static final String UNDERSCORE = "_";
  private static final String ZIP_FILE_EXTENSION = ".zip";
  private static final String SUCCESS_FOLDER_NAME = "success";
  private static final String FAIL_FOLDER_NAME = "fail";
  private static final String PNG_FILE_EXTENSION = ".png";
  private static final String OM_FOLDER_NAME = "om";
  private final List<ScreenshotBytes> screenshots = new ArrayList<>();
  private ScreenshotConfig property;
  private String commissionNumber;

  private Container() {
  }

  private static String getEnv() {
    return System.getenv("ENV");
  }

  public static ScreenshotContainer create() {
    return new Container();
  }

  public ScreenshotStorage getStorage(ScreenshotConfig property, String commissionNumber) {
    this.property = property;
    this.commissionNumber = commissionNumber;
    return this;
  }

  @Override
  public void addScreenshot(byte[] bytes) {
    screenshots.add(new ScreenshotBytes(bytes));
  }

  @SneakyThrows
  public void writeToZipAndStore(boolean success) {
    if (isEligibleForStoringScreenShot()) {
      try {
        byte[] byteArray = getByteArrayOutputStreamFor().toByteArray();
        String fileName = makeFileName(commissionNumber, success);
        ScreenshotBucket bucket = property.createBucket();
        bucket.put(byteArray, fileName);
      } catch (Exception e) {
        log.error("Could not upload zip to S3.", e);
        return;
      }
      log.info("Uploaded screenshots to S3");
    }
  }

  private boolean isEligibleForStoringScreenShot() {
    return doesAtLeastOneScreenshotExists()
        && Boolean.TRUE.equals(property.getEnabled());
  }

  private boolean doesAtLeastOneScreenshotExists() {
    return isNotEmpty(screenshots);
  }

  private ByteArrayOutputStream getByteArrayOutputStreamFor() throws IOException {
    int name = 0;

    var baos = new ByteArrayOutputStream();
    try (var zos = new ZipOutputStream(baos)) {

      for (var input : screenshots) {
        var entry = new ZipEntry(++name + PNG_FILE_EXTENSION);
        entry.setSize(input.bytes.length);
        zos.putNextEntry(entry);
        zos.write(input.bytes);
      }

      zos.closeEntry();
    }
    return baos;
  }

  private String makeFileName(String commissionNumber, boolean success) {
    var now = LocalDateTime.now();
    return getEnv()
        + FORWARD_SLASH
        + OM_FOLDER_NAME
        + FORWARD_SLASH
        + now.getYear()
        + FORWARD_SLASH
        + (success ? SUCCESS_FOLDER_NAME : FAIL_FOLDER_NAME)
        + FORWARD_SLASH
        + now.format(property.createNameFormatter())
        + UNDERSCORE
        + commissionNumber
        + ZIP_FILE_EXTENSION;
  }


  @AllArgsConstructor
  public static class ScreenshotBytes {

    byte[] bytes;
  }
}
