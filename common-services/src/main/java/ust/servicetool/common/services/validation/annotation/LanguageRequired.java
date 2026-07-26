package ust.servicetool.common.services.validation.annotation;

import ust.servicetool.common.services.domain.lang.LanguageCode;
import ust.servicetool.common.services.validation.validator.LanguageRequiredValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = LanguageRequiredValidator.class)
@Documented
public @interface LanguageRequired {

    String message() default "Required languages are missing";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    LanguageCode[] value();
}
