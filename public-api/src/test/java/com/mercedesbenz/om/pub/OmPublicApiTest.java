package com.mercedesbenz.om.pub;

import com.mercedesbenz.om.pub.config.MockedDataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ContextConfiguration(classes = MockedDataSource.class)
@ExtendWith(SpringExtension.class)
class OmPublicApiTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void testContextLoads() {
        assertEquals("order-management-public-api", applicationContext.getId());
        assertThat(applicationContext.getBeanDefinitionNames()).isNotEmpty();
    }
}
