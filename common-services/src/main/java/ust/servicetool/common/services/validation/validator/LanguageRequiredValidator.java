package ust.servicetool.common.services.validation.validator;

import ust.servicetool.common.services.domain.lang.LanguageCode;
import ust.servicetool.common.services.validation.annotation.LanguageRequired;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Map;

public class LanguageRequiredValidator implements ConstraintValidator<LanguageRequired, Map<LanguageCode, String>> {

    private LanguageCode[] requiredLanguages;

    @Override
    public void initialize(LanguageRequired constraintAnnotation) {
        this.requiredLanguages = constraintAnnotation.value();
    }

    @Override
    public boolean isValid(Map<LanguageCode, String> value, ConstraintValidatorContext context) {
        if (value == null) {
            return requiredLanguages == null;
        }
        if (requiredLanguages == null) {
            return true;
        }
        return Arrays.stream(requiredLanguages).allMatch(languageCode -> {
            var text = value.get(languageCode);
            return StringUtils.isNotBlank(text);
        });
    }
}
