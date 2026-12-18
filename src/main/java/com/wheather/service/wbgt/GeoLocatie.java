package com.wheather.service.wbgt;

import lombok.Getter;

import java.time.LocalDate;

@Getter
public enum GeoLocatie {

    DIEPENBEEK(50.91, 5.42, "Europe/Brussels"),
    HASSELT(50.93, 5.34, "Europe/Brussels"),
    BRUSSEL(50.85, 4.35, "Europe/Brussels"),
    ANTWERPEN(51.22, 4.40, "Europe/Brussels"),
    BALEN(51.17, 5.17, "Europe/Brussels");

    private final double latitude;
    private final double longitude;
    private final String timezone;

    // Constructor voor de enum-waarden
    GeoLocatie(double latitude, double longitude, String timezone) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.timezone = timezone;
    }
}
