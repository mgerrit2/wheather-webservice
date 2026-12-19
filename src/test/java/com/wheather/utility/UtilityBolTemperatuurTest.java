package com.wheather.utility;

import org.junit.jupiter.api.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UtilityBolTemperatuurTest {

    private static final ZoneId BRUSSELS = ZoneId.of("Europe/Brussels");
    private static final double LAT_BALEN = 51.17;
    private static final double LON_BALEN = 5.17;

    @Test
    void returnsAirTemperatureAtNight() {
        ZonedDateTime midnight = ZonedDateTime.of(2026, 6, 21, 0, 0, 0, 0, BRUSSELS);

        double result = Utility.calculateGlobeTemperature(
                18.0, 70.0, 12.0, 20.0, LAT_BALEN, LON_BALEN, midnight
        );

        assertEquals(18.0, result, 1e-9);
    }

    @Test
    void globeTemperatureExceedsAirTemperatureOnSunnySummerDay() {
        ZonedDateTime noon = ZonedDateTime.of(2026, 6, 21, 13, 0, 0, 0, BRUSSELS);

        double tg = Utility.calculateGlobeTemperature(
                28.0, 50.0, 8.0, 0.0, LAT_BALEN, LON_BALEN, noon
        );

        assertFalse(Double.isNaN(tg));
        assertFalse(Double.isInfinite(tg));
        assertTrue(tg > 28.0, "Expected Tg above air temperature during sunny midday");
    }

    @Test
    void higherWindReducesGlobeTemperature() {
        ZonedDateTime noon = ZonedDateTime.of(2026, 6, 21, 13, 0, 0, 0, BRUSSELS);

        double lowWindTg = Utility.calculateGlobeTemperature(
                28.0, 50.0, 3.0, 10.0, LAT_BALEN, LON_BALEN, noon
        );
        double highWindTg = Utility.calculateGlobeTemperature(
                28.0, 50.0, 35.0, 10.0, LAT_BALEN, LON_BALEN, noon
        );

        assertTrue(highWindTg < lowWindTg, "Higher wind speed should increase convective cooling");
    }

    @Test
    void heavierCloudCoverReducesGlobeTemperature() {
        ZonedDateTime noon = ZonedDateTime.of(2026, 6, 21, 13, 0, 0, 0, BRUSSELS);

        double clearSkyTg = Utility.calculateGlobeTemperature(
                28.0, 50.0, 10.0, 0.0, LAT_BALEN, LON_BALEN, noon
        );
        double overcastTg = Utility.calculateGlobeTemperature(
                28.0, 50.0, 10.0, 100.0, LAT_BALEN, LON_BALEN, noon
        );

        assertTrue(overcastTg < clearSkyTg, "Overcast sky should lower solar heating");
    }

    @Test
    void clampsOutOfRangeHumidityAndCloudPercent() {
        ZonedDateTime noon = ZonedDateTime.of(2026, 6, 21, 13, 0, 0, 0, BRUSSELS);

        double clamped = Utility.calculateGlobeTemperature(
                25.0, 150.0, 10.0, -20.0, LAT_BALEN, LON_BALEN, noon
        );
        double expected = Utility.calculateGlobeTemperature(
                25.0, 100.0, 10.0, 0.0, LAT_BALEN, LON_BALEN, noon
        );

        assertEquals(expected, clamped, 1e-9);
    }
}