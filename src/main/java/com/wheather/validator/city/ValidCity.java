package com.wheather.validator.city;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validates that a city or municipality name contains only allowed Unicode
 * letters, combining marks, and standard name separators.
 *
 * <p>Uses {@link CityValidator} for backend validation instead of {@code @Pattern}
 * so Springdoc does not export Java-specific Unicode regex syntax into the
 * OpenAPI specification used by Swagger UI.
 */
@Documented
@Constraint(validatedBy = CityValidator.class)
@Target({ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidCity {

    /**
     * Error message returned when validation fails.
     *
     * @return the default validation error message
     */
    String message() default "must be a valid city name";

    /**
     * Validation groups this constraint belongs to.
     *
     * @return the validation groups
     */
    Class<?>[] groups() default {};

    /**
     * Custom payload metadata attached to the constraint violation.
     *
     * @return the payload types
     */
    Class<? extends Payload>[] payload() default {};
}
