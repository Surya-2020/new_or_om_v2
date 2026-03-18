package com.mercedesbenz.om.rpa.script;

import java.time.Duration;
import java.time.Instant;

public class ElapsedTimeCalculator {

  private ElapsedTimeCalculator() {
  }

  public static long calculateDurationInSeconds(Instant start, Instant end) {
    return Duration.between(start, end)
                   .getSeconds();
  }
}
