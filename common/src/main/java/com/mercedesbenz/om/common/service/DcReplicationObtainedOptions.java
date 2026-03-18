package com.mercedesbenz.om.common.service;

import java.util.List;
import java.util.Optional;

public interface DcReplicationObtainedOptions {

  List<String> getOptionCodes();

  Optional<String> getColor();
}
