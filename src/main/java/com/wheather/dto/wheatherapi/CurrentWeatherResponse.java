package com.wheather.dto.wheatherapi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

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
public record CurrentWeatherResponse(
        LocationDto location,
        CurrentDto current
) {

    /**
     * Geographic, administrative, and local time information for a weather location.
     *
     * @param name           city or place name
     * @param region         region, state, or province name
     * @param country        country name
     * @param lat            latitude in decimal degrees
     * @param lon            longitude in decimal degrees
     * @param tzId           IANA timezone identifier (e.g., {@code Europe/London})
     * @param localtimeEpoch current local time as a Unix epoch timestamp in seconds
     * @param localtime      current local date and time formatted as {@code yyyy-MM-dd HH:mm}
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record LocationDto(
            String name,
            String region,
            String country,
            double lat,
            double lon,
            @JsonProperty("tz_id") String tzId,
            @JsonProperty("localtime_epoch") long localtimeEpoch,
            String localtime
    ) {}

    /**
     * Current weather measurements, forecasts, and solar radiation metrics.
     *
     * @param lastUpdatedEpoch last observation update time as a Unix epoch timestamp in seconds
     * @param lastUpdated      last observation update time formatted as {@code yyyy-MM-dd HH:mm}
     * @param tempC            air temperature in degrees Celsius
     * @param tempF            air temperature in degrees Fahrenheit
     * @param isDay            daylight indicator ({@code 1} for day, {@code 0} for night)
     * @param condition        textual description, icon URL, and code for the weather condition
     * @param windMph          wind speed in miles per hour
     * @param windKph          wind speed in kilometers per hour
     * @param windDegree       wind direction in meteorological degrees (0–360)
     * @param windDir          wind direction as a 16-point compass abbreviation (e.g., {@code SW})
     * @param pressureMb       barometric pressure in millibars (hPa)
     * @param pressureIn       barometric pressure in inches of mercury
     * @param precipMm         precipitation amount in millimeters
     * @param precipIn         precipitation amount in inches
     * @param humidity         relative humidity as a percentage (0–100)
     * @param cloud            cloud cover as a percentage (0–100)
     * @param feelsLikeC       feels-like temperature in degrees Celsius
     * @param feelsLikeF       feels-like temperature in degrees Fahrenheit
     * @param windchillC       wind chill temperature in degrees Celsius
     * @param windchillF       wind chill temperature in degrees Fahrenheit
     * @param heatIndexC       heat index temperature in degrees Celsius
     * @param heatIndexF       heat index temperature in degrees Fahrenheit
     * @param dewpointC        dew point temperature in degrees Celsius
     * @param dewpointF        dew point temperature in degrees Fahrenheit
     * @param visKm            visibility distance in kilometers
     * @param visMiles         visibility distance in miles
     * @param uv               UV index
     * @param gustMph          wind gust speed in miles per hour
     * @param gustKph          wind gust speed in kilometers per hour
     * @param willItRain       rain indicator ({@code 1} if rain is expected, {@code 0} otherwise)
     * @param chanceOfRain     probability of rain as a percentage (0–100)
     * @param willItSnow       snow indicator ({@code 1} if snow is expected, {@code 0} otherwise)
     * @param chanceOfSnow     probability of snow as a percentage (0–100)
     * @param wetbulbC         wet-bulb temperature in degrees Celsius
     * @param wetbulbF         wet-bulb temperature in degrees Fahrenheit
     * @param shortRad         shortwave solar radiation (W/m²)
     * @param diffRad          diffuse solar radiation (W/m²)
     * @param dni              direct normal irradiance (W/m²)
     * @param gti              global tilted irradiance (W/m²)
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CurrentDto(
            @JsonProperty("last_updated_epoch") long lastUpdatedEpoch,
            @JsonProperty("last_updated") String lastUpdated,
            @JsonProperty("temp_c") double tempC,
            @JsonProperty("temp_f") double tempF,
            @JsonProperty("is_day") int isDay,
            ConditionDto condition,
            @JsonProperty("wind_mph") double windMph,
            @JsonProperty("wind_kph") double windKph,
            @JsonProperty("wind_degree") int windDegree,
            @JsonProperty("wind_dir") String windDir,
            @JsonProperty("pressure_mb") double pressureMb,
            @JsonProperty("pressure_in") double pressureIn,
            @JsonProperty("precip_mm") double precipMm,
            @JsonProperty("precip_in") double precipIn,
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
            @JsonProperty("vis_km") double visKm,
            @JsonProperty("vis_miles") double visMiles,
            double uv,
            @JsonProperty("gust_mph") double gustMph,
            @JsonProperty("gust_kph") double gustKph,
            @JsonProperty("will_it_rain") int willItRain,
            @JsonProperty("chance_of_rain") int chanceOfRain,
            @JsonProperty("will_it_snow") int willItSnow,
            @JsonProperty("chance_of_snow") int chanceOfSnow,
            @JsonProperty("wetbulb_c") double wetbulbC,
            @JsonProperty("wetbulb_f") double wetbulbF,
            @JsonProperty("short_rad") double shortRad,
            @JsonProperty("diff_rad") double diffRad,
            double dni,
            double gti
    ) {}

    /**
     * Summary of the current sky/weather condition.
     *
     * @param text human-readable condition description (e.g., {@code Cloudy})
     * @param icon protocol-relative URL pointing to the condition icon image
     * @param code WeatherAPI numeric condition code
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ConditionDto(
            String text,
            String icon,
            int code
    ) {}

}
