package com.wheather.dto.meteo;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CurrentData(
        @JsonProperty("temperature_2m") double temperature2m,
        @JsonProperty("relative_humidity_2m") double relativeHumidity2m,
        @JsonProperty("shortwave_radiation") double shortwaveRadiation
) {}
