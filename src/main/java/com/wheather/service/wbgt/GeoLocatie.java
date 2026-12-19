package com.wheather.service.wbgt;

import lombok.Getter;

@Getter
public enum GeoLocatie {

    DIEPENBEEK(50.91, 5.42, GeoLocatie.EUROPE_BRUSSEL_STRING),
    HASSELT(50.93, 5.34, GeoLocatie.EUROPE_BRUSSEL_STRING),
    BRUSSEL(50.85, 4.35, GeoLocatie.EUROPE_BRUSSEL_STRING),
    ANTWERPEN(51.22, 4.40, GeoLocatie.EUROPE_BRUSSEL_STRING),
    BALEN(51.17, 5.17, GeoLocatie.EUROPE_BRUSSEL_STRING);

    private static final String EUROPE_BRUSSEL_STRING = "Europe/Brussels";

    private final double latitude;
    private final double longitude;
    private final String timezone;

    GeoLocatie(double latitude, double longitude, String timezone) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.timezone = timezone;
    }
}
