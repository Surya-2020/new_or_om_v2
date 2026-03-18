package com.mercedesbenz.om.internal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@EnableWebMvc
@SpringBootApplication
@ConfigurationPropertiesScan
@EnableAspectJAutoProxy
@EnableScheduling
@EntityScan("com.mercedesbenz.om.common")
@ComponentScan({
        "com.mercedesbenz.om.common",
        "com.mercedesbenz.om.internal"
})
@EnableJpaRepositories("com.mercedesbenz.om.common")
public class OmInternalApplication {

    public static void main(String[] args) {
        SpringApplication.run(OmInternalApplication.class, args);
    }

}
