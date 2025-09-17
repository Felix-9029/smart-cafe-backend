package de.felix.smartcafe.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Collection;

public class ValidEnumValidator implements ConstraintValidator<ValidEnum, Object> {

    private Class<? extends Enum<?>> enumClass;

    @Override
    public void initialize(ValidEnum constraintAnnotation) {
        this.enumClass = constraintAnnotation.enumClass();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        if (value instanceof Collection<?>) {
            for (Object item : (Collection<?>) value) {
                if (!isValidEnum(item)) {
                    return false;
                }
            }
            return true;
        }
        return isValidEnum(value);
    }

    private boolean isValidEnum(Object value) {
        if (value == null || !enumClass.isInstance(value)) {
            return false;
        }
        for (Enum<?> enumVal : enumClass.getEnumConstants()) {
            if (enumVal.name().equals(((Enum<?>) value).name())) {
                return true;
            }
        }
        return false;
    }
}
