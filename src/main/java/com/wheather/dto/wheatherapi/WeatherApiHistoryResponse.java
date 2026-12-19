package com.wheather.dto.wheatherapi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
    public record Location(
            @Schema(description = "City or place name", example = "London")
            String name,

            @Schema(description = "Country name", example = "United Kingdom")
            String region,
            String country,
            double lat,
            double lon,
            @JsonProperty("tz_id") String tzId,
            @JsonProperty("localtime_epoch") long localtimeEpoch,
            String localtime
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Forecast(
            List<ForecastDay> forecastday
    ) {
        public Forecast {
            forecastday = forecastday == null ? List.of() : List.copyOf(forecastday);
        }
    }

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

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Day(
            @JsonProperty("maxtemp_c") double maxTempC,
            @JsonProperty("maxtemp_f") double maxTempF,
            @JsonProperty("mintemp_c") double minTempC,
            @JsonProperty("mintemp_f") double minTempF,
            @JsonProperty("avgtemp_c") double avgTempC,
            @JsonProperty("avgtemp_f") double avgTempF,
            @JsonProperty("maxwind_mph") double maxWindMph,
            @JsonProperty("maxwind_kph") double maxWindKph,
            @JsonProperty("totalprecip_mm") double totalPrecipMm,
            @JsonProperty("totalprecip_in") double totalPrecipIn,
            @JsonProperty("totalsnow_cm") double totalSnowCm,
            @JsonProperty("avgvis_km") double avgVisKm,
            @JsonProperty("avgvis_miles") double avgVisMiles,
            @JsonProperty("avghumidity") int avgHumidity,
            @JsonProperty("daily_will_it_rain") int dailyWillItRain,
            @JsonProperty("daily_chance_of_rain") int dailyChanceOfRain,
            @JsonProperty("daily_will_it_snow") int dailyWillItSnow,
            @JsonProperty("daily_chance_of_snow") int dailyChanceOfSnow,
            Condition condition,
            double uv
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Astro(
            String sunrise,
            String sunset,
            String moonrise,
            String moonset,
            @JsonProperty("moon_phase") String moonPhase,
            @JsonProperty("moon_illumination") int moonIllumination
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Hour(
            @JsonProperty("time_epoch") long timeEpoch,
            String time,
            @JsonProperty("temp_c") double tempC,
            @JsonProperty("temp_f") double tempF,
            @JsonProperty("is_day") int isDay,
            Condition condition,
            @JsonProperty("wind_mph") double windMph,
            @JsonProperty("wind_kph") double windKph,
            @JsonProperty("wind_degree") int windDegree,
            @JsonProperty("wind_dir") String windDir,
            @JsonProperty("pressure_mb") double pressureMb,
            @JsonProperty("pressure_in") double pressureIn,
            @JsonProperty("precip_mm") double precipMm,
            @JsonProperty("precip_in") double precipIn,
            @JsonProperty("snow_cm") double snowCm,
            int humidity,
            int cloud,
            @JsonProperty("feelslike_c") double feelsLikeC,
            @JsonProperty("feelslike_f") double feelsLikeF,
            @JsonProperty("windchill_c") double windchillC,
            @JsonProperty("windchill_f") double windchillF,
            @JsonProperty("heatindex_c") double heatIndexC,
            @JsonProperty("heatindex_f") double heatIndexF,
            @JsonProperty("dewpoint_c") double dewpointC,
            @JsonProperty("dewpoint_f") double dewpointF,
            @JsonProperty("will_it_rain") int willItRain,
            @JsonProperty("chance_of_rain") int chanceOfRain,
            @JsonProperty("will_it_snow") int willItSnow,
            @JsonProperty("chance_of_snow") int chanceOfSnow,
            @JsonProperty("vis_km") double visKm,
            @JsonProperty("vis_miles") double visMiles,
            @JsonProperty("gust_mph") double gustMph,
            @JsonProperty("gust_kph") double gustKph,
            double uv
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Condition(
            String text,
            String icon,
            int code
    ) {}
}