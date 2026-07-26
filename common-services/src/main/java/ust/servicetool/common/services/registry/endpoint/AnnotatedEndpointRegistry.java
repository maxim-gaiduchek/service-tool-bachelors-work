package ust.servicetool.common.services.registry.endpoint;

import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;

import java.lang.annotation.Annotation;
import java.util.Arrays;

public class AnnotatedEndpointRegistry<T extends Annotation> extends EndpointRegistry {

    private final Class<T> annotationClass;

    public AnnotatedEndpointRegistry(Class<T> annotationClass) {
        this.annotationClass = annotationClass;
    }

    @Override
    protected boolean shouldIncludeEndpoint(RequestMappingInfo requestMappingInfo, HandlerMethod handlerMethod) {
        var method = handlerMethod.getMethod();
        var controllerClass = method.getDeclaringClass();
        return hasAnnotation(controllerClass.getDeclaredAnnotations()) ||
               hasAnnotation(method.getDeclaredAnnotations());
    }

    private boolean hasAnnotation(Annotation[] annotations) {
        return annotations != null && Arrays.stream(annotations)
                .anyMatch(annotation ->
                        annotation.annotationType().equals(annotationClass) ||
                        annotation.annotationType().isAnnotationPresent(annotationClass)
                );
    }
}
