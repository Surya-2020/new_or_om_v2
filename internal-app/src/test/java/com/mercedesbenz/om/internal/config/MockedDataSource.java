package com.mercedesbenz.om.internal.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MockedDataSource {
    @Bean
    public MockData mockData() {
      return new MockData();
    }
}

