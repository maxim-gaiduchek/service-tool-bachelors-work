package ust.servicetool.common.security.endpoint.annotation;

import io.swagger.v3.oas.annotations.Hidden;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Hidden
public @interface TechnicalEndpoint {
}
