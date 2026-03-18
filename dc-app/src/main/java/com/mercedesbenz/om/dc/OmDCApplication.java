package com.mercedesbenz.om.dc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@EnableWebMvc
@SpringBootApplication
@ConfigurationPropertiesScan
@EnableScheduling
@EntityScan("com.mercedesbenz.om.common")
@ComponentScan({
    "com.mercedesbenz.om.common",
    "com.mercedesbenz.om.dc"
})
@EnableJpaRepositories("com.mercedesbenz.om.common")
public class OmDCApplication {

  public static void main(String[] args) {
    SpringApplication.run(OmDCApplication.class, args);
  }

}
