package ust.servicetool.common.services.validation.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import ust.servicetool.common.services.validation.validator.EmailValidator;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = EmailValidator.class)
public @interface Email {

    String message() default "Invalid email address pattern";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
