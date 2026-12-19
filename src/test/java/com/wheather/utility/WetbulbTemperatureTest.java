package com.wheather.utility;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WetbulbTemperatureTest {

    @ParameterizedTest
    @CsvSource({
            "25.0, 50.0",
            "30.0, 80.0",
            "15.0, 20.0",
            "5.0, 95.0"
    })
    void returnsFiniteValueNotExceedingDryBulbTemperature(double tempC, double rh) {
        double twb = Utility.wetbulbTemperature(tempC, rh);

        assertFalse(Double.isNaN(twb));
        assertFalse(Double.isInfinite(twb));
        assertTrue(twb <= tempC, "Wet-bulb temperature should not exceed dry-bulb temperature");
    }

    @Test
    void clampsRelativeHumidityBelowOneToOnePercent() {
        double clampedLow = Utility.wetbulbTemperature(25.0, -10.0);
        double atOnePercent = Utility.wetbulbTemperature(25.0, 1.0);

        assertEquals(atOnePercent, clampedLow, 1e-9);
    }

    @Test
    void clampsRelativeHumidityAboveHundredToHundredPercent() {
        double clampedHigh = Utility.wetbulbTemperature(25.0, 150.0);
        double atHundredPercent = Utility.wetbulbTemperature(25.0, 100.0);

        assertEquals(atHundredPercent, clampedHigh, 1e-9);
    }

    @Test
    void increasesWithHigherRelativeHumidityAtConstantTemperature() {
        double dry = Utility.wetbulbTemperature(30.0, 30.0);
        double humid = Utility.wetbulbTemperature(30.0, 85.0);

        assertTrue(humid > dry, "Higher relative humidity should yield a higher wet-bulb temperature");
    }

    @Test
    void increasesWithHigherAirTemperatureAtConstantHumidity() {
        double cooler = Utility.wetbulbTemperature(15.0, 60.0);
        double warmer = Utility.wetbulbTemperature(32.0, 60.0);

        assertTrue(warmer > cooler, "Higher air temperature should yield a higher wet-bulb temperature");
    }
}