package com.wheather.dto.opentopodata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(name = "OpenTopoDataResponse", description = "Response DTO for Open Topo Data elevation lookups")
public record OpenTopoDataResponse(
        @Schema(description = "Elevation lookup results per requested coordinate")
        List<ElevationResultDto> results,

        @Schema(description = "API status indicator", example = "OK")
        String status
) {

    public OpenTopoDataResponse {
        results = results == null ? List.of() : List.copyOf(results);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @Schema(name = "ElevationResult", description = "Elevation and coordinate details for a single point")
    public record ElevationResultDto(
            @Schema(description = "Elevation dataset used", example = "mapzen")
            String dataset,

            @Schema(description = "Elevation above sea level in meters", example = "45.0")
            double elevation,

            @Schema(description = "Coordinates returned for the matched point")
            LocationDto location
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    @Schema(name = "ElevationLocation", description = "Latitude and longitude of the queried point")
    public record LocationDto(
            @Schema(description = "Latitude in decimal degrees", example = "50.9056")
            double lat,

            @JsonProperty("lng")
            @Schema(description = "Longitude in decimal degrees", example = "5.4186")
            double lon
    ) {}
}
