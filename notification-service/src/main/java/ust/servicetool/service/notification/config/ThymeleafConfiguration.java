package ust.servicetool.service.notification.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.nio.charset.StandardCharsets;
import java.util.Set;

@Configuration
public class ThymeleafConfiguration {

    private static final String TEMPLATES_PREFIX = "templates/";
    private static final String TEXT_TEMPLATES_PATTERN = "text/*";
    private static final String TEXT_TEMPLATES_SUFFIX = ".txt";

    @Bean
    public ClassLoaderTemplateResolver textTemplateResolver() {
        return buildTextTemplateResolver();
    }

    public static ClassLoaderTemplateResolver buildTextTemplateResolver() {
        var resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix(TEMPLATES_PREFIX);
        resolver.setSuffix(TEXT_TEMPLATES_SUFFIX);
        resolver.setResolvablePatterns(Set.of(TEXT_TEMPLATES_PATTERN));
        resolver.setTemplateMode(TemplateMode.TEXT);
        resolver.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resolver.setCacheable(false);
        resolver.setCheckExistence(true);
        resolver.setOrder(0);
        return resolver;
    }
}
