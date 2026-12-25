package com.wheather.dto.wheatherapi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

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
public record CurrentWeatherResponse(
        @Schema(description = "Geographic, administrative, and local time metadata for the queried location")
        LocationDto location,

        @Schema(description = "Current weather observations and derived meteorological metrics")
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
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record LocationDto(
            @Schema(description = "City or place name", example = "London")
            String name,

            @Schema(description = "Region, state, or province name", example = "City of London, Greater London")
            String region,

            @Schema(description = "Country name", example = "United Kingdom")
            String country,

            @Schema(description = "Latitude in decimal degrees", example = "51.5171")
            Double lat,

            @Schema(description = "Longitude in decimal degrees", example = "-0.1062")
            Double lon,

            @Schema(description = "IANA timezone identifier", example = "Europe/London")
            @JsonProperty("tz_id") String tzId,

            @Schema(description = "Current local date and time (yyyy-MM-dd HH:mm)", example = "2026-12-18 13:40")
            @JsonProperty("localtime_epoch") Long localtimeEpoch,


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
     * @param wetbulbC         wet-bulb temperature in degrees Celsius(vochttemperatuur)
     * @param wetbulbF         wet-bulb temperature in degrees Fahrenheit
     * @param shortRad         shortwave solar radiation (W/m²)
     * @param diffRad          diffuse solar radiation (W/m²)
     * @param dni              direct normal irradiance (W/m²)
     * @param gti              global tilted irradiance (W/m²)
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(name = "CurrentWeatherObservation", description = "Current weather metrics and radiation values")
    public record CurrentDto(
            @JsonProperty("last_updated_epoch")
            @Schema(description = "Last observation update time as Unix epoch seconds", example = "1797600600")
            long lastUpdatedEpoch,

            @JsonProperty("last_updated")
            @Schema(description = "Last observation update time (yyyy-MM-dd HH:mm)", example = "2026-12-18 13:30")
            String lastUpdated,

            @Schema(description = "Air temperature in degrees Celsius", example = "10.1")
            @JsonProperty("temp_c") Double tempC,

            @Schema(description = "Air temperature in degrees Fahrenheit", example = "50.2")
            @JsonProperty("temp_f") Double tempF,

            @Schema(description = "Daylight indicator (1 = day, 0 = night)", allowableValues = {"0", "1"}, example = "1")
            @JsonProperty("is_day") Integer isDay,

            @Schema(description = "Weather condition summary")
            ConditionDto condition,

            @Schema(description = "Wind speed in miles per hour", example = "6.9")
            @JsonProperty("wind_mph") Double windMph,

            @Schema(description = "Wind speed in kilometers per hour", example = "11.2")
            @JsonProperty("wind_kph") Double windKph,

            @Schema(description = "Wind direction in meteorological degrees", minimum = "0", maximum = "360", example = "217")
            @JsonProperty("wind_degree") Integer windDegree,

            @Schema(description = "16-point compass wind direction", example = "SW")
            @JsonProperty("wind_dir") String windDir,

            @Schema(description = "Barometric pressure in millibars (hPa)", example = "993.0")
            @JsonProperty("pressure_mb") Double pressureMb,

            @Schema(description = "Barometric pressure in inches of mercury", example = "29.32")
            @JsonProperty("pressure_in") Double pressureIn,

            /**
             * @see <a href="https://www.youtube.com/watch?v=KsnhbEaChfQ">
             * What is Precipitation?</a>
             */
            @Schema(description = "Precipitation(any liquid or solid water that condenses in " +
                    "the atmosphere and falls to the ground under gravity)" +
                    " amount in millimeters", example = "0.01")
            @JsonProperty("precip_mm") Double precipMm,

            /**
             *  @see <a href="https://www.youtube.com/watch?v=KsnhbEaChfQ">
             *  What is Precipitation?</a>
             */
            @Schema(description = "Precipitation(any liquid or solid water that condenses " +
                    "in the atmosphere and falls to the ground under gravity)" +
                    " amount in inches", example = "0.0")
            @JsonProperty("precip_in") Double precipIn,

            @Schema(description = "Relative humidity percentage", minimum = "0", maximum = "100", example = "94")
            Integer humidity,

            @Schema(description = "Cloud cover percentage", minimum = "0", maximum = "100", example = "75")
            Integer cloud,

            @Schema(description = "Feels-like temperature in degrees Celsius", example = "8.6")
            @JsonProperty("feelslike_c") Double feelsLikeC,

            @Schema(description = "Feels-like temperature in degrees Fahrenheit", example = "47.4")
            @JsonProperty("feelslike_f") Double feelsLikeF,

            @Schema(description = "Wind chill temperature in degrees Celsius", example = "8.9")
            @JsonProperty("windchill_c") Double windchillC,

            @Schema(description = "Wind chill temperature in degrees Fahrenheit", example = "48.0")
            @JsonProperty("windchill_f") Double windchillF,

            @Schema(description = "Heat index temperature in degrees Celsius", example = "10.4")
            @JsonProperty("heatindex_c") Double heatIndexC,

            @Schema(description = "Heat index temperature in degrees Fahrenheit", example = "50.6")
            @JsonProperty("heatindex_f") Double heatIndexF,

            /**
             * The dew point is the temperature air must be cooled to (at constant pressure) for it to
             * become completely saturated with water vapor—meaning 100% relative humidity.
             * Once air hits its dew point, excess moisture condenses into dew, fog, or cloud droplets.
             */
            @Schema(description = "Dew point temperature in degrees Celsius", example = "7.3")
            @JsonProperty("dewpoint_c") Double dewpointC,

            @Schema(description = "Dew point temperature in degrees Fahrenheit", example = "45.1")
            @JsonProperty("dewpoint_f") Double dewpointF,

            @Schema(description = "Visibility distance in kilometers", example = "10.0")
            @JsonProperty("vis_km") Double visKm,

            @Schema(description = "Visibility distance in miles", example = "6.0")
            @JsonProperty("vis_miles") Double visMiles,

            @Schema(description = "UV index", example = "0.4")
            Double uv,

            @Schema(description = "Wind gust speed in miles per hour", example = "19.1")
            @JsonProperty("gust_mph") Double gustMph,

            @Schema(description = "Wind gust speed in kilometers per hour", example = "30.7")
            @JsonProperty("gust_kph") Double gustKph,

            @Schema(description = "Rain indicator (1 = yes, 0 = no)", allowableValues = {"0", "1"}, example = "0")
            @JsonProperty("will_it_rain") Integer willItRain,

            @Schema(description = "Probability of rain percentage", minimum = "0", maximum = "100", example = "22")
            @JsonProperty("chance_of_rain") Integer chanceOfRain,

            @Schema(description = "Snow indicator (1 = yes, 0 = no)", allowableValues = {"0", "1"}, example = "0")
            @JsonProperty("will_it_snow") Integer willItSnow,

            @Schema(description = "Probability of snow percentage", minimum = "0", maximum = "100", example = "0")
            @JsonProperty("chance_of_snow") Integer chanceOfSnow,

            @Schema(description = "  wet-bulb temperature in degrees Celsius(vochttemperatuur)", example = "8.7")
            @JsonProperty("wetbulb_c") Double wetbulbC,

            @Schema(description = "Wet-bulb temperature in degrees Fahrenheit", example = "47.7")
            @JsonProperty("wetbulb_f") Double wetbulbF,

            @Schema(description = "Shortwave solar radiation in W/m²", example = "207.7")
            @JsonProperty("short_rad") Double shortRad,

            @Schema(description = "Diffuse solar radiation in W/m²", example = "101.55")
            @JsonProperty("diff_rad") Double diffRad,

            @Schema(description = "Direct normal irradiance in W/m²", example = "417.23")
            Double dni,

            @Schema(description = "Global tilted irradiance in W/m²", example = "90.22")
            Double gti
    ) {}

    /**
     * Summary of the current sky/weather condition.
     *
     * @param text human-readable condition description (e.g., {@code Cloudy})
     * @param icon protocol-relative URL pointing to the condition icon image
     * @param code WeatherAPI numeric condition code
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(name = "WeatherCondition", description = "Sky and weather condition details")
    public record ConditionDto(

            @Schema(description = "Human-readable condition text", example = "Cloudy")
            String text,

            @Schema(description = "Protocol-relative icon URL", example = "//cdn.weatherapi.com/weather/64x64/day/119.png")
            String icon,

            @Schema(description = "WeatherAPI numeric condition code", example = "1006")
            Integer code
    ) {}
}
