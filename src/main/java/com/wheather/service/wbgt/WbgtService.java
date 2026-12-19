package com.wheather.service.wbgt;


import com.wheather.dto.wbgt.WbgtParameterDTO;
import com.wheather.dto.wbgt.WbgtResonse;
import com.wheather.service.meteo.MeteoWeatherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;


/**
 * Service responsible for calculating the Wet Bulb Globe Temperature (WBGT)
 * index based on real-time meteorological metrics and classifying operational safety profiles.
 *
 * @see <a href="https://koreystringer.institute.uconn.edu/wet-bulb-globe-temperature-monitoring/">Korey Stringer Institute Reference</a>
 */
@Log4j2
@RequiredArgsConstructor
@Service
public class WbgtService {

    private static final String FLAG_COLOR_BLACK = "black";

    private final MeteoWeatherService meteoWeatherService;

    /**
     * Calculates the outdoor or indoor WBGT index and produces tailored environmental
     * work-rest thresholds based on corporate safety guidelines.
     *
     * @param wbgtParameter Data transfer object containing location profiles and ambient configurations.
     * @return WbgtResonse structured assessment data detailing constraint flags and action steps.
     * @throws IllegalArgumentException if the provided payload or city context is invalid.
     * <img href="https://koreystringer.institute.uconn.edu/wet-bulb-globe-temperature-monitoring/" />
     */
    public WbgtResonse calculate(WbgtParameterDTO wbgtParameter){

        if (wbgtParameter == null || wbgtParameter.city() == null) {
            log.warn("Invalid execution payload passed to WBGT calculus framework.");
            throw new IllegalArgumentException("WBGT target location context must be specified.");
        }

        // 1. Resolve location profile safely
        GeoLocatie locatie = GeoLocatie.valueOf(wbgtParameter.city().toUpperCase());
        var result = meteoWeatherService.getWbgtParameters(locatie);

        double resultCalculation;

        if(wbgtParameter.metZon()){
            resultCalculation = (0.7 * result.vocht_temperatuur())
                                + (0.2 * result.bol_temperatuur())
                                + (0.1 * result.lucht_temperatuur());
        }else{
            resultCalculation = (0.7 * result.vocht_temperatuur())
                                + (0.3 * result.bol_temperatuur());
        }

        log.debug("Calculated thermal index for [{}] - Value: {}°C", locatie, resultCalculation);

        // calculate type of work
        if(resultCalculation < 25.5){
            return WbgtResonse.builder()
                    .temperature(resultCalculation)
                    .type_of_work("Light Work;Moderate Work;Heavy Work")
                    .risk_assessment("no Threat")
                    .flag_color("green")
                    .Operational_Action_Plan("""
                            Normal operations.
                            """)
                    .build();

        } else if(resultCalculation >=25.5 && resultCalculation <= 27.7){

            return WbgtResonse.builder()
                    .temperature(resultCalculation)
                    .risk_assessment("Low Threat")
                    .type_of_work("Light Work;Moderate Work;Heavy Work:50 min work / 10 min rest")
                    .flag_color("white")
                    .Operational_Action_Plan("""
                            Normal operations. 
                            Provide at least 3 separate hydration breaks per hour.
                            """)
                    .build();

        } else if(resultCalculation >=27.8 && resultCalculation <= 29.4) {
            return WbgtResonse.builder()
                    .temperature(resultCalculation)
                    .type_of_work("""
                            Light Work;Moderate Work:50 min work / 10 min rest;Heavy Work:30 min work / 30 min rest
                            """)
                    .risk_assessment("Moderate Threat")
                    .flag_color("orange")
                    .Operational_Action_Plan("""
                            Discretion advised for unacclimatized personnel. 
                            Ensure mandatory water breaks every 20 minutes.
                            """)
                    .build();

        } else if(resultCalculation >=29.5 && resultCalculation <= 31) {
            return WbgtResonse.builder()
                    .temperature(resultCalculation)
                    .type_of_work("""
                            Light Work;Moderate Work:30 min work / 30 min rest;Heavy Work:0 min work / 40 min rest
                            """)
                    .risk_assessment("High Threat")
                    .flag_color("rood")
                    .Operational_Action_Plan("""
                         Limit intense training sessions to 2 hours maximum. 
                         Remove heavy armor/unnecessary outerwear.
                            """)
                    .build();
        } else if(resultCalculation >=31 && resultCalculation <= 32.2) {
            return WbgtResonse.builder()
                    .temperature(resultCalculation)
                    .type_of_work("""
                            Light Work:30 min work / 30 min rest;
                            Moderate Work:20 min work / 40 min rest / 30 min rest;
                            Heavy Work:Halt non-essential operations
                            """)
                    .risk_assessment("Severe Threat")
                    .flag_color(FLAG_COLOR_BLACK)
                    .Operational_Action_Plan("""
                       Restrict strenuous activity to 1 hour maximum. 
                       All unacclimatized activities must cease entirely.ust cease entirely.
                            """)
                    .build();
        } else if(resultCalculation >32.2) {
            return WbgtResonse.builder()
                    .temperature(resultCalculation)
                    .type_of_work("""
                            Cancel all outdoor physical tasks and sports.
                            """)
                    .risk_assessment("Extreme Threat")
                    .flag_color(FLAG_COLOR_BLACK)
                    .Operational_Action_Plan("""
                       Cancel all outdoor physical tasks and sports.
                            """)
                    .build();
        }

        // 4. Safe operational catch-all for any extreme conditions exceeding 32.2°C
        return WbgtResonse.builder()
                .temperature(resultCalculation)
                .type_of_work("Cancel all outdoor physical tasks and sports.")
                .risk_assessment("Extreme Threat")
                .flag_color(FLAG_COLOR_BLACK)
                .Operational_Action_Plan("Cancel all outdoor physical tasks and sports.")
                .build();

    }


}
