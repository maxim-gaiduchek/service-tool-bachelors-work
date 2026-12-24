package ust.servicetool.service.root.domain.general.validation.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.apache.commons.lang3.StringUtils;
import ust.servicetool.service.root.domain.general.dto.ModelDto;
import ust.servicetool.service.root.domain.general.validation.annotation.ExistingOrNewModel;

public class ExistingOrNewModelValidator implements ConstraintValidator<ExistingOrNewModel, ModelDto> {

    @Override
    public boolean isValid(ModelDto model, ConstraintValidatorContext context) {
        if (model == null || model.getId() != null) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        var nameValid = StringUtils.isNotBlank(model.getName());
        if (!nameValid) {
            addViolation(context, "name", "New model's name must not be blank");
        }
        var manufacturerValid = model.getManufacturer() != null && model.getManufacturer().getId() != null;
        if (!manufacturerValid) {
            addViolation(context, "manufacturer", "New model's manufacturer must not be null");
        }
        return nameValid && manufacturerValid;
    }

    private void addViolation(ConstraintValidatorContext context, String field, String message) {
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
    }
}
