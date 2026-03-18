package com.mercedesbenz.om.rpa.driver;

import com.mercedesbenz.om.rpa.service.JobName;
import java.util.Map;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class DriverDispatcher {

  private Map<JobName, MaybeUninitializedDriver> driverByJobName;

  public Driver getDriverFor(JobName jobName) {
    return driverByJobName.get(jobName)
                          .initialize();
  }
}
