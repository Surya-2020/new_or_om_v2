package com.mercedesbenz.om.common.notification.resolver;

import com.mercedesbenz.om.common.dto.email.EmailType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class EmailBodyResolver {

    private final SpringTemplateEngine springTemplateEngine;

    public String resolve(EmailType emailType, Map<String, Object> parameters) {
        var context = new Context();
        context.setVariables(parameters);
        return springTemplateEngine.process(emailType.getTemplateName(), context);
    }
}
