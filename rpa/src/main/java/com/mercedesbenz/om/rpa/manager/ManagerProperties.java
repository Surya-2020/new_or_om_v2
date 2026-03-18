package com.mercedesbenz.om.rpa.manager;

import com.mercedesbenz.om.rpa.container.ScreenshotConfig;
import com.mercedesbenz.om.rpa.property.RpaProperty.Credentials;

public interface ManagerProperties {

  String getUrl();

  ScreenshotConfig getScreenshotProperty();

  Credentials getCreationUserCredentials();

  Credentials getAmendmentUserCredentials();

  Credentials getReplicationUserCredentials();
}
