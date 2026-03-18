package com.mercedesbenz.om.rpa.property;

import com.mercedesbenz.om.rpa.service.JobName;

public interface JobProperty {

  boolean isJobActiveFor(JobName jobName);
}
