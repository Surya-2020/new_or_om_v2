package com.mercedesbenz.om.common.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ThreadPoolExecutorServiceConfig {

  @Bean
  public ExecutorService threadPoolExecutor() {
    return Executors.newFixedThreadPool(10);
  }
}
