package com.wheather.dto.opentopodata;

/**
 * Response payload containing the queried WGS84 coordinates and ground elevation.
 *
 * @param lat             latitude in decimal degrees
 * @param lon             longitude in decimal degrees
 * @param elevationMeters ground elevation in meters
 */
public record ElevationResponse(
        double lat,
        double lon,
        double elevationMeters
) {
}