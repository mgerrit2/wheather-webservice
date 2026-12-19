package com.wheather.utility;

import java.time.ZonedDateTime;

public class Utility {

    private Utility() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    /**
     * Benadert de natteboltemperatuur (in graden Celsius) met de empirische formule
     * van Stull op basis van luchttemperatuur en relatieve luchtvochtigheid.
     *
     * <p>Let op: de formule van Stull benadert in de eerste plaats een
     * psychrometrische natteboltemperatuur en houdt geen rekening met straling,
     * windsnelheid of afwijkende luchtdruk. Voor fysieke consistentie wordt
     * {@code rh} begrensd tot {@code [1.0, 100.0]} en wordt de uitkomst afgetopt
     * op {@code t}.
     *
     * @param t  droge luchttemperatuur in graden Celsius
     * @param rh relatieve luchtvochtigheid in procenten (verwacht bereik 0–100)
     * @return benaderde natteboltemperatuur in graden Celsius, niet hoger dan {@code t}
     */
    public static double berekenNatuurlijkeVochtTemperatuur(double t, double rh) {
        double clampedRh = Math.clamp(rh, 1.0, 100.0);
        double twb = t * Math.atan(0.151977 * Math.sqrt(clampedRh + 8.313659))
                + Math.atan(t + clampedRh)
                - Math.atan(clampedRh - 1.676331)
                + 0.00391838 * Math.pow(clampedRh, 1.5) * Math.atan(0.023101 * clampedRh)
                - 4.686035;
        return Math.min(twb, t);
    }



    // ... existing berekenNatuurlijkeVochtTemperatuur ...

    /**
     * Benadert de zwarte-boltemperatuur (Globe Temperature Tg in °C) volgens het
     * fysische energiebalansmodel van Liljegren et al. (2008).
     *
     * @param tempC         droge luchttemperatuur in °C
     * @param rh            relatieve luchtvochtigheid in % (0–100)
     * @param windKph       windsnelheid in km/u (op 10m hoogte; wordt omgerekend naar 2m)
     * @param cloudPercent  bewolkingsgraad in % (0–100)
     * @param latitude      breedtegraad van de locatie
     * @param longitude     lengtegraad van de locatie
     * @param dateTime      lokale datum en tijd (voor zonnestand)
     * @return benaderde zwarte-boltemperatuur (Tg) in °C
     */
    public static double berekenBolTemperatuur(
            double tempC,
            double rh,
            double windKph,
            double cloudPercent,
            double latitude,
            double longitude,
            ZonedDateTime dateTime) {

        double tempK = tempC + 273.15;
        double clampedRh = Math.clamp(rh, 1.0, 100.0);
        double clampedCloud = Math.clamp(cloudPercent, 0.0, 100.0);

        // 1. Zonnestand & inkomende zonnestraling (W/m²) schatten
        double solarAltitudeDeg = berekenZonneHoogte(latitude, longitude, dateTime);
        if (solarAltitudeDeg <= 0.0) {
            // 's Nachts: geen directe zonnestraling, Tg ligt zeer dicht bij luchttemperatuur
            return tempC;
        }

        double sinAlt = Math.sin(Math.toRadians(solarAltitudeDeg));
        // Heldere hemel instraling (Kasten-Czeplak benadering)
        double clearSkyIrradiance = Math.max(0.0, 990.0 * sinAlt - 30.0);
        // Correctie voor bewolking
        double cloudFraction = clampedCloud / 100.0;
        double solarIrradiance = clearSkyIrradiance * (1.0 - 0.75 * Math.pow(cloudFraction, 3.4));

        // 2. Windsnelheid omrekenen van km/u (10m weerstation) naar m/s op 2m hoogte
        double wind10m = Math.max(0.1, windKph / 3.6);
        double wind2m = Math.max(0.1, wind10m * Math.pow(2.0 / 10.0, 0.2));

        // 3. Atmosferische emissiviteit (Brutsaert / cloud-adjusted)
        double eSat = 6.112 * Math.exp((17.67 * tempC) / (tempC + 243.5)); // hPa
        double vaporPressure = (clampedRh / 100.0) * eSat;
        double clearSkyEmissivity = 0.575 * Math.pow(vaporPressure, 1.0 / 7.0);
        double atmEmissivity = clearSkyEmissivity * (1.0 - 0.84 * cloudFraction) + 0.84 * cloudFraction;

        // 4. Fysische constanten voor standaard 150mm zwarte bol (Liljegren)
        final double sigma = 5.670374419e-8; // Stefan-Boltzmann constante (W/m²K⁴)
        final double globeDiameter = 0.15;    // 150 mm standaard zwarte bol
        final double globeEmissivity = 0.95;  // Emissiviteit matzwart
        final double globeAlbedo = 0.05;      // Reflectie matzwart
        final double surfaceAlbedo = 0.20;    // Gemiddelde grondreflectie (gras/asfalt)
        final double directFraction = 0.75 * (1.0 - cloudFraction);
        final double diffuseFraction = 1.0 - directFraction;

        // 5. Iteratief oplossen van de warmtebalans voor Tg (in Kelvin)
        double tgK = tempK + 2.0; // Startschatting
        for (int i = 0; i < 50; i++) {
            double tFilmK = 0.5 * (tgK + tempK);

            // Luchteigenschappen bij filmtemperatuur
            double thermalConductivity = 0.0241 + 0.000075 * (tFilmK - 273.15); // W/(m·K)
            double kinematicViscosity = 1.328e-5 * Math.pow(tFilmK / 273.15, 1.75); // m²/s
            double reynolds = (wind2m * globeDiameter) / kinematicViscosity;
            double prandtl = 0.71;

            // Convectieve warmteoverdrachtscoëfficiënt (bol)
            double nusselt = 2.0 + 0.6 * Math.pow(reynolds, 0.5) * Math.pow(prandtl, 1.0 / 3.0);
            double hConv = (nusselt * thermalConductivity) / globeDiameter;

            // Absorptie van kortgolvige zonnestraling
            double shortwaveAbsorbed = (1.0 - globeAlbedo) * solarIrradiance * (
                    (directFraction / (2.0 * sinAlt))
                            + 0.5 * diffuseFraction
                            + 0.5 * surfaceAlbedo
            );

            // Langgolvige stralingsbalans
            double longwaveIn = 0.5 * globeEmissivity * sigma * Math.pow(tempK, 4) * (atmEmissivity + 1.0);

            // Nieuwe Tg uit stralings- en convectie-evenwicht
            double f = globeEmissivity * sigma * Math.pow(tgK, 4) + hConv * (tgK - tempK) - shortwaveAbsorbed - longwaveIn;
            double df = 4.0 * globeEmissivity * sigma * Math.pow(tgK, 3) + hConv;

            double delta = f / df;
            tgK -= delta;
            if (Math.abs(delta) < 1e-4) {
                break;
            }
        }

        return tgK - 273.15;
    }

    /**
     * Berekent de zonnehoogte (in graden boven de horizon) op basis van locatie en tijdstip.
     */
    private static double berekenZonneHoogte(double lat, double lon, ZonedDateTime dateTime) {
        ZonedDateTime utc = dateTime.withZoneSameInstant(java.time.ZoneOffset.UTC);
        int dayOfYear = utc.getDayOfYear();
        double fractionalHour = utc.getHour() + utc.getMinute() / 60.0 + utc.getSecond() / 3600.0;

        double gamma = (2.0 * Math.PI / 365.0) * (dayOfYear - 1 + (fractionalHour - 12.0) / 24.0);

        // Declinatie van de zon (radialen)
        double decl = 0.006918
                - 0.399912 * Math.cos(gamma)
                + 0.070257 * Math.sin(gamma)
                - 0.006758 * Math.cos(2 * gamma)
                + 0.000907 * Math.sin(2 * gamma)
                - 0.002697 * Math.cos(3 * gamma)
                + 0.001480 * Math.sin(3 * gamma);

        // Tijdsvereffening (minuten)
        double eqTime = 229.18 * (0.000075
                + 0.001868 * Math.cos(gamma)
                - 0.032077 * Math.sin(gamma)
                - 0.014615 * Math.cos(2 * gamma)
                - 0.040849 * Math.sin(2 * gamma));

        double timeOffset = eqTime + 4.0 * lon;
        double trueSolarTime = fractionalHour * 60.0 + timeOffset;
        double hourAngleDeg = (trueSolarTime / 4.0) - 180.0;

        double latRad = Math.toRadians(lat);
        double haRad = Math.toRadians(hourAngleDeg);

        double sinAltitude = Math.sin(latRad) * Math.sin(decl)
                + Math.cos(latRad) * Math.cos(decl) * Math.cos(haRad);

        return Math.toDegrees(Math.asin(Math.clamp(sinAltitude, -1.0, 1.0)));
    }

}
