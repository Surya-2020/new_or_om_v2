package com.mercedesbenz.om.rpa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@EnableWebMvc
@SpringBootApplication
@EnableScheduling
@ConfigurationPropertiesScan
@EntityScan("com.mercedesbenz.om.common")
@ComponentScan({
    "com.mercedesbenz.om.common",
    "com.mercedesbenz.om.rpa"
})
@EnableJpaRepositories("com.mercedesbenz.om.common")
@ConfigurationProperties("com.mercedesbenz.om.rpa.property")
public class OmRpaApplication {


  public static void main(String[] args) {
    SpringApplication.run(OmRpaApplication.class, args);
  }

}
