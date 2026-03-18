package com.mercedesbenz.om.pub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;


@EnableWebMvc
@SpringBootApplication
@ConfigurationPropertiesScan
@EntityScan("com.mercedesbenz.om.common")
@ComponentScan({
        "com.mercedesbenz.om.pub",
        "com.mercedesbenz.om.common"
})
@EnableJpaRepositories("com.mercedesbenz.om.common")
public class OmPublicApi {

    public static void main(String[] args) {
        SpringApplication.run(OmPublicApi.class, args);
    }
}
