package com.wheather.service.wbgt;

import com.wheather.dto.wbgt.WbgtParameterDTO;
import com.wheather.dto.wbgt.WbgtResonse;
import com.wheather.dto.wheatherapi.CurrentWeatherResponse;
import com.wheather.interfaceimpl.WbgtServiceInterface;
import com.wheather.interfaceimpl.WheatherAPInterface;
import com.wheather.utility.Utility;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.context.MessageSource;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Locale;
import java.util.Optional;

/**
 * Primary {@link WbgtServiceInterface} implementation that calculates the Wet-Bulb Globe
 * Temperature (WBGT) using current weather data from {@link WheatherAPInterface}.
 *
 * <p>Supports both outdoor (with solar radiation / globe temperature) and indoor/shaded
 * WBGT formulas, maps the resulting temperature to a {@link RiskTier}, and resolves
 * localized safety recommendations via {@link MessageSource}.</p>
 */
@Log4j2
@RequiredArgsConstructor
@Service
@Primary
public class WbgtServiceWheatherAPI implements WbgtServiceInterface {

    private final WheatherAPInterface wheatherAPI;
    private static final  String FLAG_COLOR_BLACK = "black";
    private final MessageSource messageSource;

    /**
     * Internal classification of WBGT heat-stress risk tiers.
     * Each tier defines an i18n message key suffix and a corresponding flag color
     * consumed by the frontend.
     */
    private enum RiskTier {
        NONE("none", "green"),
        LOW("low", "white"),
        MODERATE("moderate", "orange"),
        HIGH("high", "red"),
        SEVERE("severe", "red-pulsing"),
        EXTREME("extreme", "red-pulsing");

        private final String key;
        private final String flagColor;

        RiskTier(String key, String flagColor) {
            this.key = key;
            this.flagColor = flagColor;
        }
    }

    /**
     * Calculates WBGT data and localized guidance using the default {@code nl-BE} locale.
     *
     * @param wbgtParameter input parameters containing the target city and sun-exposure flag
     * @return an {@link Optional} containing the calculated {@link WbgtResonse},
     *         or {@link Optional#empty()} if no weather data is available for the city
     * @throws IllegalArgumentException if {@code wbgtParameter} or its city is {@code null}
     */
    @Override
    public Optional<WbgtResonse> getWbgtData(WbgtParameterDTO wbgtParameter) {
        return getWbgtData(wbgtParameter, "nl-BE");
    }

    /**
     * Calculates WBGT data and localized safety recommendations for the given parameters and language.
     *
     * <ul>
     *   <li>With sun exposure ({@code metZon == true}): {@code 0.7 * wetBulb + 0.2 * globe + 0.1 * dryBulb}</li>
     *   <li>Without sun exposure ({@code metZon == false}): {@code 0.7 * wetBulb + 0.3 * dryBulb}</li>
     * </ul>
     *
     * @param wbgtParameter input parameters containing the target city and sun-exposure flag
     * @param language      BCP 47 language tag (e.g., {@code "nl-BE"}, {@code "en"}, {@code "fr_BE"})
     * @return an {@link Optional} containing the calculated {@link WbgtResonse},
     *         or {@link Optional#empty()} if no weather data is returned by the provider
     * @throws IllegalArgumentException if {@code wbgtParameter} or {@code wbgtParameter.city()} is {@code null}
     */
    @Override
    public Optional<WbgtResonse> getWbgtData(WbgtParameterDTO wbgtParameter, String language) {

        if (wbgtParameter == null || wbgtParameter.city() == null) {
            log.warn("Invalid execution payload passed to WBGT calculus framework.");
            throw new IllegalArgumentException("WBGT target location context must be specified.");
        }

        var result = wheatherAPI.getcurrentWheatherData(wbgtParameter.city());

        if (result.isEmpty()) {
            return Optional.empty();
        }


        var current = result.map(CurrentWeatherResponse::current);
        var location = result.map(CurrentWeatherResponse::location);

        double resultCalculation;

        double vochtTemperatuur =  current
                .map(CurrentWeatherResponse.CurrentDto::wetbulbC)
                .orElse(0.0);

        double luchtTemperatuur =  current
                .map(CurrentWeatherResponse.CurrentDto::tempC)
                .orElse(0.0);

        if(wbgtParameter.metZon()){

            double bolTemperatuur = Utility.calculateGlobeTemperature(
                    luchtTemperatuur,
                    vochtTemperatuur,
                    current.map(CurrentWeatherResponse.CurrentDto::windKph).orElse(0.0),
                    current.map(CurrentWeatherResponse.CurrentDto::cloud)
                            .map(Integer::doubleValue)
                            .orElse(0.0),
                    location.map(CurrentWeatherResponse.LocationDto::lat).orElse(0.0),
                    location.map(CurrentWeatherResponse.LocationDto::lon).orElse(0.0),
                    ZonedDateTime.now(ZoneId.of(location.map(CurrentWeatherResponse.LocationDto::tzId).orElse("UTC")))
            );

            resultCalculation = (0.7 * vochtTemperatuur)
                    + (0.2 * bolTemperatuur)
                    + (0.1 * luchtTemperatuur);
        }else{
            resultCalculation = (0.7 * vochtTemperatuur)
                    + (0.3 * luchtTemperatuur);
        }

        Locale locale = resolveLocale(language);
        RiskTier tier = resolveTier(resultCalculation);

        if(log.isDebugEnabled()) {
            String keyPrefix = "wbgt." + tier.key;
            log.info("MessageSource={}, locale={}, keyPrefix={}",
                    messageSource.getClass().getName(), locale, keyPrefix);
        }

        return Optional.of(WbgtResonse.builder()
                .temperature(resultCalculation)
                .type_of_work(msg("wbgt." + tier.key + ".work", locale))
                .risk_assessment(msg("wbgt." + tier.key + ".risk", locale))
                .flag_color(tier.flagColor)
                .Operational_Action_Plan(msg("wbgt." + tier.key + ".action", locale))
                .build());
    }

    /**
     * Maps a calculated WBGT temperature (in °C) to its corresponding {@link RiskTier}.
     *
     * @param wbgt calculated WBGT value in degrees Celsius
     * @return the matching {@link RiskTier}
     */
    private RiskTier resolveTier(double wbgt) {
        if (wbgt < 25.5) return RiskTier.NONE;
        if (wbgt <= 27.7) return RiskTier.LOW;
        if (wbgt <= 29.4) return RiskTier.MODERATE;
        if (wbgt < 31.0) return RiskTier.HIGH;
        if (wbgt <= 32.2) return RiskTier.SEVERE;
        return RiskTier.EXTREME;
    }

    /**
     * Resolves a localized message from {@link MessageSource}, falling back to the message code
     * itself if no translation is found.
     *
     * @param code   the message property key
     * @param locale the target locale
     * @return the localized text, or {@code code} if missing
     */
    private String msg(String code, Locale locale) {
        return messageSource.getMessage(code, null, code, locale);
    }

    /**
     * Normalizes a language tag into a {@link Locale}.
     * Defaults to {@code nl-BE} when the input is blank or invalid, and defaults the country
     * to {@code BE} when only a language code is supplied.
     *
     * @param language raw language tag (underscores or hyphens accepted)
     * @return the resolved {@link Locale}
     */
    private Locale resolveLocale(String language) {
        if (language == null || language.isBlank()) {
            return Locale.of("nl", "BE");
        }
        Locale parsed = Locale.forLanguageTag(language.trim().replace('_', '-'));
        if (parsed.getLanguage().isBlank()) {
            return Locale.of("nl", "BE");
        }
        return parsed.getCountry().isBlank()
                ? Locale.of(parsed.getLanguage().toLowerCase(Locale.ROOT), "BE")
                : parsed;
    }
}
