package com.wheather.dto.wheatherapi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * Response DTO representing current weather conditions returned by WeatherAPI's
 * {@code /v1/current.json} endpoint.
 *
 * <p>Unknown JSON properties are ignored during deserialization to remain
 * forward-compatible with future API additions.
 *
 * @param location geographic and timezone metadata for the queried location
 * @param current  current weather observations and derived meteorological metrics
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(
        name = "CurrentWeatherResponse",
        description = "Current weather response payload from WeatherAPI /v1/current.json"
)
public record WeatherApiHistoryResponse(
        @Schema(description = "Geographic, administrative, and local time metadata for the queried location")
        Location location,

        @Schema(description = "Current weather observations and derived meteorological metrics")
        Forecast forecast
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Location(
            @Schema(description = "City or place name", example = "London")
            String name,

            @Schema(description = "Country name", example = "United Kingdom")
            String region,
            String country,
            Double lat,
            Double lon,
            @JsonProperty("tz_id") String tzId,
            @JsonProperty("localtime_epoch") long localtimeEpoch,
            String localtime
    ) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Forecast(
            List<ForecastDay> forecastday
    ) {
        public Forecast {
            forecastday = forecastday == null ? List.of() : List.copyOf(forecastday);
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ForecastDay(
            String date,
            @JsonProperty("date_epoch") long dateEpoch,
            Day day,
            Astro astro,
            List<Hour> hour
    ) {
        public ForecastDay {
            hour = hour == null ? List.of() : List.copyOf(hour);
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Day(
            @JsonProperty("maxtemp_c") Double maxTempC,
            @JsonProperty("maxtemp_f") Double maxTempF,
            @JsonProperty("mintemp_c") Double minTempC,
            @JsonProperty("mintemp_f") Double minTempF,
            @JsonProperty("avgtemp_c") Double avgTempC,
            @JsonProperty("avgtemp_f") Double avgTempF,
            @JsonProperty("maxwind_mph") Double maxWindMph,
            @JsonProperty("maxwind_kph") Double maxWindKph,
            @JsonProperty("totalprecip_mm") Double totalPrecipMm,
            @JsonProperty("totalprecip_in") Double totalPrecipIn,
            @JsonProperty("totalsnow_cm") Double totalSnowCm,
            @JsonProperty("avgvis_km") Double avgVisKm,
            @JsonProperty("avgvis_miles") Double avgVisMiles,
            @JsonProperty("avghumidity") Double avgHumidity,
            @JsonProperty("daily_will_it_rain") Integer dailyWillItRain,
            @JsonProperty("daily_chance_of_rain") Integer dailyChanceOfRain,
            @JsonProperty("daily_will_it_snow") Integer dailyWillItSnow,
            @JsonProperty("daily_chance_of_snow") Integer dailyChanceOfSnow,
            Condition condition,
            Double uv
    ) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Astro(
            String sunrise,
            String sunset,
            String moonrise,
            String moonset,
            @JsonProperty("moon_phase") String moonPhase,
            @JsonProperty("moon_illumination") Integer moonIllumination
    ) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Hour(
            @JsonProperty("time_epoch") Long timeEpoch,
            String time,
            @JsonProperty("temp_c") Double tempC,
            @JsonProperty("temp_f") Double tempF,
            @JsonProperty("is_day") Integer isDay,
            Condition condition,
            @JsonProperty("wind_mph") Double windMph,
            @JsonProperty("wind_kph") Double windKph,
            @JsonProperty("wind_degree") Integer windDegree,
            @JsonProperty("wind_dir") String windDir,
            @JsonProperty("pressure_mb") Double pressureMb,
            @JsonProperty("pressure_in") Double pressureIn,
            @JsonProperty("precip_mm") Double precipMm,
            @JsonProperty("precip_in") Double precipIn,
            @JsonProperty("snow_cm") Double snowCm,
            Integer humidity,
            Integer cloud,
            @JsonProperty("feelslike_c") Double feelsLikeC,
            @JsonProperty("feelslike_f") Double feelsLikeF,
            @JsonProperty("windchill_c") Double windchillC,
            @JsonProperty("windchill_f") Double windchillF,
            @JsonProperty("heatindex_c") Double heatIndexC,
            @JsonProperty("heatindex_f") Double heatIndexF,
            @JsonProperty("dewpoint_c") Double dewpointC,
            @JsonProperty("dewpoint_f") Double dewpointF,
            @JsonProperty("will_it_rain") Integer willItRain,
            @JsonProperty("chance_of_rain") Integer chanceOfRain,
            @JsonProperty("will_it_snow") Integer willItSnow,
            @JsonProperty("chance_of_snow") Integer chanceOfSnow,
            @JsonProperty("vis_km") Double visKm,
            @JsonProperty("vis_miles") Double visMiles,
            @JsonProperty("gust_mph") Double gustMph,
            @JsonProperty("gust_kph") Double gustKph,
            Double uv
    ) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Condition(
            String text,
            String icon,
            Integer code
    ) {}
}