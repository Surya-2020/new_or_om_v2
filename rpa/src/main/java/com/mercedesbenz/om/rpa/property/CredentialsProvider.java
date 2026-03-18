package com.mercedesbenz.om.rpa.property;

import com.mercedesbenz.om.rpa.manager.ManagerProperties;
import com.mercedesbenz.om.rpa.property.RpaProperty.Credentials;

public interface CredentialsProvider {

  Credentials provide(ManagerProperties properties);
}
