package com.wheather.dto.wheatherapi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record WeatherApiHistoryResponse(
        Location location,
        Forecast forecast
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Location(
            String name,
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
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ForecastDay(
            String date,
            @JsonProperty("date_epoch") long dateEpoch,
            Day day,
            Astro astro,
            List<Hour> hour
    ) {}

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