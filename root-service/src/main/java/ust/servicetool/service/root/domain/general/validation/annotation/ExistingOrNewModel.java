package ust.servicetool.service.root.domain.general.validation.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import ust.servicetool.service.root.domain.general.validation.validator.ExistingOrNewModelValidator;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ExistingOrNewModelValidator.class)
@Documented
public @interface ExistingOrNewModel {

    String message() default "Model must have an id or a name and a manufacturer";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
