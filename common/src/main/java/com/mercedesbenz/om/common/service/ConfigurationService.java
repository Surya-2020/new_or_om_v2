package com.mercedesbenz.om.common.service;


import com.mercedesbenz.om.common.entity.Configuration;

import java.util.Set;

public interface ConfigurationService {
    Configuration fetchConfiguration(String date, String targetMarketId,
                                     String marketModel, String deModel);

    Configuration findById(long id);

    Configuration save(Configuration configuration);

    }
