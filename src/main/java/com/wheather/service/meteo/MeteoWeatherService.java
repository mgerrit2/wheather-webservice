package com.wheather.service.meteo;

import com.wheather.dto.meteo.OpenMeteoResponse;
import com.wheather.dto.wbgt.WbgtParameter;
import com.wheather.service.wbgt.GeoLocatie;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * info:
 * https://open-meteo.com/
 */
@Service
public class MeteoWeatherService  {

    private final RestClient restClient;

    // We initialiseren de RestClient met de Open-Meteo Base URL
    public MeteoWeatherService(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.baseUrl("https://api.open-meteo.com/v1").build();
    }

    public WbgtParameter getWbgtParameters(GeoLocatie geoLocatie) {

        // 1. API aanroepen voor Diepenbeek (Lat: 50.91, Lon: 5.42)
        OpenMeteoResponse response = this.restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/forecast")
                        //.queryParam("latitude", 50.91)
                        .queryParam("latitude", geoLocatie.getLatitude())
                        //.queryParam("longitude", 5.42)
                        .queryParam("longitude", geoLocatie.getLongitude())
                        .queryParam("current", "temperature_2m,relative_humidity_2m,shortwave_radiation")
                        .queryParam("timezone", geoLocatie.getTimezone())
                        .build())
                .retrieve()
                .body(OpenMeteoResponse.class);

        if (response == null || response.current() == null) {
            throw new IllegalStateException("Kon geen weerdata ophalen van Open-Meteo");
        }

        var current = response.current();

        // 2. Logica toepassen voor de parameters
        double luchtTemp = current.temperature2m();
        boolean metZon = current.shortwaveRadiation() > 100.0; // Zon schijnt bij > 100 W/m²

        // Berekening vochttemperatuur (twb) via een benadering (Stull's formule)
        double vochtTemp = berekenNatuurlijkeVochtTemperatuur(luchtTemp, current.relativeHumidity2m());

        // Schatten van boltemperatuur (tg) op basis van de zon-intensiteit
        double bolTemp = luchtTemp;
        if (metZon) {
            // Felle zon voegt stralingshitte toe aan de zwarte bol (max ~12°C tot 15°C extra)
            double stralingsToeslag = Math.min(15.0, current.shortwaveRadiation() / 60.0);
            bolTemp += stralingsToeslag;
        }

        // 3. Retourneer jouw 42Crunch-ready WbgtParameter Record middels de Lombok Builder
        return WbgtParameter.builder()
                .lucht_temperatuur(luchtTemp)
                .vocht_temperatuur(vochtTemp)
                .bol_temperatuur(bolTemp)
                .met_zon(metZon)
                .build();
    }

    /**
     * Stull's formule voor het benaderen van de natteboltemperatuur (twb)
     * op basis van luchttemperatuur en relatieve vochtigheid.
     */
    private double berekenNatuurlijkeVochtTemperatuur(double t, double rh) {
        return t * Math.atan(0.151977 * Math.sqrt(rh + 8.313659))
                + Math.atan(t + rh)
                - Math.atan(rh - 1.676331)
                + 0.00391838 * Math.pow(rh, 1.5) * Math.atan(0.023101 * rh)
                - 4.686035;
    }
}
