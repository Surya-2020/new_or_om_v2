package com.mercedesbenz.om.common.util;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;

import java.util.Objects;

@Configuration
@RequiredArgsConstructor
public class ApplicationContextUtil {
    private static final String APP_NAME_PROPERTY = "spring.application.name";
    private static final String EXTERNAL_APP_NAME = "order-management-external-app";

    private final ApplicationContext context;

    public boolean isExternalApp() {
        return Objects.equals(context.getEnvironment().getProperty(APP_NAME_PROPERTY),
                EXTERNAL_APP_NAME);
    }
}
