package com.mercedesbenz.om.common.config;

import com.mercedesbenz.om.common.brand.BrandProperty;
import com.mercedesbenz.om.common.kafka.property.KafkaProperty;
import com.mercedesbenz.om.common.kafka.property.KeyStoreProperty;
import com.mercedesbenz.om.common.kafka.property.TrustStoreProperty;
import com.mercedesbenz.om.common.property.AbhProperty;
import com.mercedesbenz.om.common.property.AsyncProperty;
import com.mercedesbenz.om.common.property.BwfpsProperty;
import com.mercedesbenz.om.common.property.CcsProperty;
import com.mercedesbenz.om.common.property.CusmesProperty;
import com.mercedesbenz.om.common.property.DelasProperty;
import com.mercedesbenz.om.common.property.EmailProperty;
import com.mercedesbenz.om.common.property.OptionalCodesProperty;
import com.mercedesbenz.om.common.property.ProxyProperty;
import com.mercedesbenz.om.common.property.VarProperty;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({
    CcsProperty.class,
    AbhProperty.class,
    ProxyProperty.class,
    AsyncProperty.class,
    BwfpsProperty.class,
    EmailProperty.class,
    OptionalCodesProperty.class,
    KafkaProperty.class,
    KeyStoreProperty.class,
    TrustStoreProperty.class,
    VarProperty.class,
    DelasProperty.class,
    CusmesProperty.class
})
public class ConfigurationPropertiesConfig {

}
