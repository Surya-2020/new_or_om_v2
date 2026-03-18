package com.mercedesbenz.om.external;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@EnableWebMvc
@EnableScheduling
@SpringBootApplication
@ConfigurationPropertiesScan
@EntityScan("com.mercedesbenz.om.common")
@ComponentScan({
        "com.mercedesbenz.om.common",
        "com.mercedesbenz.om.external"
})
@EnableJpaRepositories("com.mercedesbenz.om.common")
public class OmExternalApplication {

    public static void main(String[] args) {
        SpringApplication.run(OmExternalApplication.class, args);
    }

}
