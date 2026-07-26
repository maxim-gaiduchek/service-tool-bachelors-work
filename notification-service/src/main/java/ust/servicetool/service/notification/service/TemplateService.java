package ust.servicetool.service.notification.service;

import ust.servicetool.service.notification.domain.EmailTemplate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TemplateService {

    private final TemplateEngine templateEngine;

    public TemplateBuilder templateBuilder(EmailTemplate emailTemplate) {
        return new TemplateBuilder(templateEngine, emailTemplate.getPath());
    }

    @RequiredArgsConstructor
    public static class TemplateBuilder {

        private final TemplateEngine templateEngine;
        private final String path;
        private final Map<String, Object> variables = new HashMap<>();

        public TemplateBuilder var(String name, Object value) {
            variables.put(name, value);
            return this;
        }

        public TemplateBuilder vars(Map<String, Object> vars) {
            variables.putAll(vars);
            return this;
        }

        public String build() {
            var context = new Context();
            context.setVariables(variables);
            return templateEngine.process(path, context);
        }
    }
}
