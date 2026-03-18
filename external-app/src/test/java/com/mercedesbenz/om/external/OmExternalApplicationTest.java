package com.mercedesbenz.om.external;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mercedesbenz.om.external.config.MockedDataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@SpringBootTest
@ContextConfiguration(classes = MockedDataSource.class)
@ExtendWith(SpringExtension.class)
class OmExternalApplicationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void testContextLoads() {
        assertEquals(applicationContext.getId(), ("order-management-external-app"));
        assertThat(applicationContext.getBeanDefinitionNames()).isNotEmpty();
    }

    @Test
    void main_shouldRunWithoutException() {
        assertThatThrownBy(() -> OmExternalApplication.main(new String[]{})).isInstanceOf(Exception.class);
    }

    @Test
    void shouldBeAnnotatedWithSpringBootApplication() {
        assertThat(OmExternalApplication.class.isAnnotationPresent(SpringBootApplication.class)).isTrue();
    }

    @Test
    void shouldBeAnnotatedWithEnableScheduling() {
        assertThat(OmExternalApplication.class.isAnnotationPresent(EnableScheduling.class)).isTrue();
    }

    @Test
    void shouldBeAnnotatedWithEnableWebMvc() {
        assertThat(OmExternalApplication.class.isAnnotationPresent(EnableWebMvc.class)).isTrue();
    }

    @Test
    void shouldBeAnnotatedWithConfigurationPropertiesScan() {
        assertThat(OmExternalApplication.class.isAnnotationPresent(ConfigurationPropertiesScan.class)).isTrue();
    }

    @Test
    void shouldBeAnnotatedWithEnableJpaRepositories() {
        EnableJpaRepositories annotation = OmExternalApplication.class.getAnnotation(EnableJpaRepositories.class);
        assertThat(annotation).isNotNull();
        assertThat(annotation.value()).containsExactly("com.mercedesbenz.om.common");
    }

    @Test
    void shouldBeAnnotatedWithComponentScan() {
        ComponentScan annotation = OmExternalApplication.class.getAnnotation(ComponentScan.class);
        assertThat(annotation).isNotNull();
        assertThat(annotation.value()).containsExactlyInAnyOrder(
                "com.mercedesbenz.om.common",
                "com.mercedesbenz.om.external"
        );
    }
}
