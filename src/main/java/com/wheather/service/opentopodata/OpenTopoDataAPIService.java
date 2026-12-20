package com.wheather.service.opentopodata;

import com.wheather.dto.opentopodata.OpenTopoDataResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * @see <a https://www.opentopodata.org/">Wet Bulb Calculator</a>
 */
@Service
public class OpenTopoDataAPIService {

    private final RestClient restClient;

    // We initialiseren de RestClient met de Open-Meteo Base URL
    public OpenTopoDataAPIService(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.baseUrl("https://api.opentopodata.org/v1/mapzen").build();
    }

    /**
     * Fetches the ground elevation (in meters) for the given WGS84 coordinates using
     * the configured OpenTopoData Mapzen endpoint.
     *
     * @param lat latitude in decimal degrees (e.g., {@code 50.904})
     * @param lon longitude in decimal degrees (e.g., {@code 5.420})
     * @return the first returned elevation value in meters, or {@code 0.0} if the
     *         {@code results} list is empty
     * @throws NullPointerException if the deserialized {@link OpenTopoDataResponse}
     *                              is {@code null}
     * @throws org.springframework.web.client.RestClientException if the HTTP request
     *         fails or the response cannot be decoded
     */
    public double getElevation(double lat,double lon){

        String responseTemp = this.restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .queryParam("locations", lat+","+lon)
                        .build())
                .retrieve()
                .body(String.class);



        OpenTopoDataResponse response = this.restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .queryParam("locations", lat+","+lon)
                        .build())
                .retrieve()
                .body(OpenTopoDataResponse.class);

        assert response != null;

        return response.results().stream()
                .findFirst()
                .map(OpenTopoDataResponse.ElevationResultDto::elevation)
                .orElse(0.0);
    }

}
