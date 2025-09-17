package de.felix.smartcafe.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;

import java.lang.annotation.*;

// annotation for validating enums
@Documented
@Constraint(validatedBy = ValidEnumValidator.class)
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@ReportAsSingleViolation
public @interface ValidEnum {
    Class<? extends Enum<?>> enumClass();

    String message() default "This Value is not allowed.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}