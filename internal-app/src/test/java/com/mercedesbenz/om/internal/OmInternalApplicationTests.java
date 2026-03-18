package com.mercedesbenz.om.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mercedesbenz.om.internal.config.MockedDataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@SpringBootTest
@ContextConfiguration(classes = MockedDataSource.class)
@ExtendWith(SpringExtension.class)
class OmInternalApplicationTests {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void testContextLoads() {
        assertEquals(applicationContext.getId(), ("order-management-internal-app"));
        assertThat(applicationContext.getBeanDefinitionNames()).isNotEmpty();
    }
}
