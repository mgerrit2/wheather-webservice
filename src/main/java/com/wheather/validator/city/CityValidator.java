package com.wheather.validator.city;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.text.Normalizer;
import java.util.regex.Pattern;

/**
 * Validates municipality and city names for {@link ValidCity}.
 *
 * <p>Accepts Unicode letters and combining marks (including French accents and
 * ligatures) separated by spaces, dots, hyphens, or straight/curly apostrophes,
 * while avoiding exporting a Java-only regex pattern to OpenAPI/Swagger UI.
 */
public class CityValidator implements ConstraintValidator<ValidCity, String> {

    // Requires at least one letter/mark segment, optionally joined by common name separators.
    private static final Pattern CITY_PATTERN =
            Pattern.compile("^[\\p{L}\\p{M}]+(?:[ .'-’]+[\\p{L}\\p{M}]+)*$");

    /**
     * Validates the given city name after trimming and NFC normalization.
     *
     * @param value   the candidate city name
     * @param context Bean Validation constraint context
     * @return {@code true} if {@code null} (deferred to required/nullability checks)
     *         or if the normalized value matches {@link #CITY_PATTERN}; {@code false} otherwise
     */
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Defer null/missing parameter enforcement to @RequestParam / @NotNull.
        if (value == null) {
            return true;
        }

        // Normalize decomposed accents (e.g., NFD) so pattern matching is consistent.
        String normalized = Normalizer.normalize(value.trim(), Normalizer.Form.NFC);
        return CITY_PATTERN.matcher(normalized).matches();
    }
}