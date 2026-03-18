package com.mercedesbenz.om.rpa.container;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.spy;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import lombok.AllArgsConstructor;
import org.junit.jupiter.api.Test;

class ScreenshotConfigTest {

  ScreenshotConfig cut = spy(ScreenshotConfig.class);

  @Test
  void should_createNameFormatter() {
    // given
    ScreenshotConfig screenshotConfig = new TestScreenshotConfig("YYYY");
    // when
    DateTimeFormatter result = screenshotConfig.createNameFormatter();
    // then
    assertNotNull(result);
    assertEquals("2024", result.format(LocalDate.ofYearDay(2024, 1)));
  }

  @Test
  void should_createBucket() {
    // given
    ScreenshotConfig screenshotConfig = new TestScreenshotConfig("YYYY");
    // when
    ScreenshotBucket result = screenshotConfig.createBucket();
    // then
    assertNotNull(result);
  }

  @AllArgsConstructor
  private static class TestScreenshotConfig implements ScreenshotConfig {

    private String pattern;

    @Override
    public String getPath() {
      return null;
    }

    @Override
    public String getNameFormat() {
      return pattern;
    }

    @Override
    public Boolean getEnabled() {
      return null;
    }

    @Override
    public S3BucketConfig getS3bucket() {
      return null;
    }
  }
}
