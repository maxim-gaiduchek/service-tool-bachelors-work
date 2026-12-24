package ust.servicetool.service.notification.service;

import ust.servicetool.service.notification.domain.EmailContent;
import ust.servicetool.service.notification.domain.EmailTemplate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.Context;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TemplateService {

    private final ITemplateEngine templateEngine;

    public TemplateBuilder templateBuilder(EmailTemplate emailTemplate) {
        return new TemplateBuilder(templateEngine, emailTemplate);
    }

    @RequiredArgsConstructor
    public static class TemplateBuilder {

        private final ITemplateEngine templateEngine;
        private final EmailTemplate emailTemplate;
        private final Map<String, Object> variables = new HashMap<>();
        private Object[] subjectArgs = new Object[0];

        public TemplateBuilder var(String name, Object value) {
            variables.put(name, value);
            return this;
        }

        public TemplateBuilder vars(Map<String, Object> vars) {
            variables.putAll(vars);
            return this;
        }

        public TemplateBuilder subjectArgs(Object... args) {
            subjectArgs = args;
            return this;
        }

        public EmailContent build() {
            var context = new Context();
            context.setVariables(variables);
            var subject = emailTemplate.getSubject().formatted(subjectArgs);
            var html = templateEngine.process(emailTemplate.getPath(), context);
            var text = templateEngine.process(emailTemplate.getTextPath(), context);
            return new EmailContent(subject, html, text);
        }
    }
}
