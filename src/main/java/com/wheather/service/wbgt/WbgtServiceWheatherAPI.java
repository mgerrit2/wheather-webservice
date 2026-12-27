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

@Log4j2
@RequiredArgsConstructor
@Service
@Primary
public class WbgtServiceWheatherAPI implements WbgtServiceInterface {

    private final WheatherAPInterface wheatherAPI;
    private static final  String FLAG_COLOR_BLACK = "black";
    private final MessageSource messageSource;

    private enum RiskTier {
        NONE("none", "green"),
        LOW("low", "white"),
        MODERATE("moderate", "orange"),
        HIGH("high", "red"),
        SEVERE("severe", "black"),
        EXTREME("extreme", "black");

        private final String key;
        private final String flagColor;

        RiskTier(String key, String flagColor) {
            this.key = key;
            this.flagColor = flagColor;
        }
    }

    @Override
    public Optional<WbgtResonse> getWbgtData(WbgtParameterDTO wbgtParameter) {
        return getWbgtData(wbgtParameter, "nl-BE");
    }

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

        // test waardes
        //resultCalculation= 33;

        String city = result.map(CurrentWeatherResponse::location).map(CurrentWeatherResponse.LocationDto::name).orElse("");

        //log.debug("Calculated thermal index for [{}] - Value: {}°C", city, resultCalculation);

        Locale locale = resolveLocale(language);
        RiskTier tier = resolveTier(resultCalculation);

        String keyPrefix = "wbgt." + tier.key;
        log.info("MessageSource={}, locale={}, keyPrefix={}",
                messageSource.getClass().getName(), locale, keyPrefix);

        return Optional.of(WbgtResonse.builder()
                .temperature(resultCalculation)
                .type_of_work(msg("wbgt." + tier.key + ".work", locale))
                .risk_assessment(msg("wbgt." + tier.key + ".risk", locale))
                .flag_color(tier.flagColor)
                .Operational_Action_Plan(msg("wbgt." + tier.key + ".action", locale))
                .build());
    }

    private RiskTier resolveTier(double wbgt) {
        if (wbgt < 25.5) return RiskTier.NONE;
        if (wbgt <= 27.7) return RiskTier.LOW;
        if (wbgt <= 29.4) return RiskTier.MODERATE;
        if (wbgt < 31.0) return RiskTier.HIGH;
        if (wbgt <= 32.2) return RiskTier.SEVERE;
        return RiskTier.EXTREME;
    }

    private String msg(String code, Locale locale) {
        return messageSource.getMessage(code, null, code, locale);
    }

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
