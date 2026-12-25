package com.wheather.service.belgium.municipality;

import com.wheather.dto.opendatasoft.BelgiumPostalCodeResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.text.Collator;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;

@Service
@AllArgsConstructor
public class BelgiumMunicipalityService {

    private final BelgiumMunicipalityClient  belgiumMunicipalityCl;

    /**
     * Filters cached municipalities by province, municipality code, and/or city name.
     * Blank or null criteria are ignored.
     *
     * @param province the province name or pattern
     * @param cityCode the municipality code or pattern
     * @param cityName the municipality name or pattern
     * @return an Optional containing the matching municipalities and updated count
     */
    public Optional<BelgiumPostalCodeResponse> filter(String province, String cityCode, String cityName) {
        BelgiumPostalCodeResponse response = belgiumMunicipalityCl.fetchAllMunicipalities();
        if (response == null || response.results().isEmpty()) {
            return Optional.empty();
        }

        Collator nlCollator = Collator.getInstance(Locale.forLanguageTag("nl-BE"));
        nlCollator.setStrength(Collator.PRIMARY); // case- and accent-insensitive

        List<BelgiumPostalCodeResponse.BelgiumPostalCode> matches = response.results().stream()
                .filter(record -> isBlankOrMatchesLike(nullableList(record.provNameNl()), province))
                .filter(record -> isBlankOrMatchesLike(
                        nullableList(record.postcode(), record.munCode()),
                        cityCode
                ))
                .filter(record -> isBlankOrMatchesLike(nullableList(record.munNameNl()), cityName))
                .distinct()
                .filter(distinctByKey(BelgiumPostalCodeResponse.BelgiumPostalCode::munNameNl))
                .sorted(Comparator.comparing(
                        BelgiumPostalCodeResponse.BelgiumPostalCode::munNameNl,
                        Comparator.nullsLast(nlCollator)
                ))
                .toList();

        return Optional.of(new BelgiumPostalCodeResponse(matches.size(), matches));
    }

    private static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
        Set<Object> seen = new HashSet<>();
        return t -> seen.add(keyExtractor.apply(t));
    }

    private List<String> nullableList(String... values) {
        if (values == null || values.length == 0) {
            return List.of();
        }
        List<String> result = new ArrayList<>(values.length);
        for (String value : values) {
            if (value != null) {
                result.add(value);
            }
        }
        return result;
    }

    /**
     * Evaluates whether a filter pattern should be skipped (if null/blank)
     * or applied against a list of field values.
     */
    private boolean isBlankOrMatchesLike(List<String> values, String pattern) {
        return pattern == null || pattern.isBlank() || matchesLike(values, pattern);
    }

    /**
     * Performs a case-insensitive SQL-LIKE match against a list of strings.
     * Supports '%' as a multi-character wildcard. If '%' is omitted, defaults to a substring contains check.
     *
     * @param values  the list of candidate strings from the record
     * @param pattern the search pattern (optionally containing '%' wildcards)
     * @return true if at least one candidate string matches the pattern
     */
    private boolean matchesLike(List<String> values, String pattern) {
        if (values == null || values.isEmpty()) {
            return false;
        }

        String normalized = pattern.trim().toLowerCase(Locale.ROOT);

        // If no '%' wildcard is given, behave like %normalized%
        if (!normalized.contains("%")) {
            return values.stream()
                    .anyMatch(v -> v != null && v.toLowerCase(Locale.ROOT).contains(normalized));
        }

        String regex = "\\Q" + normalized.replace("%", "\\E.*\\Q") + "\\E";
        return values.stream()
                .anyMatch(v -> v != null && v.toLowerCase(Locale.ROOT).matches(regex));
    }

}
