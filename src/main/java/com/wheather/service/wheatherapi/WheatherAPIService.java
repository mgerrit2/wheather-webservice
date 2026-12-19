package com.wheather.service.wheatherapi;

import com.wheather.dto.wbgt.WbgtParameterDTO;
import com.wheather.dto.wheatherapi.CurrentWeatherResponse;
import com.wheather.interfaceimpl.WheatherAPInterface;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Log4j2
@Service
public class WheatherAPIService implements WheatherAPInterface {

    private final RestClient restClient;

    @Value("${WEATHERAPI_KEY}")
    private String wheatherApiKey;

    public WheatherAPIService(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.baseUrl("https://api.weatherapi.com/v1").build();
    }


    public Optional<CurrentWeatherResponse> getcurrentWheatherData(WbgtParameterDTO wbgtParameter) {

        if (wbgtParameter == null || wbgtParameter.city() == null || wbgtParameter.city().isBlank()) {
            throw new IllegalArgumentException("Stad (city) mag niet leeg zijn");
        }
        if (wheatherApiKey == null || wheatherApiKey.isBlank()) {
            throw new IllegalStateException("WEATHERAPI_KEY is niet ingesteld");
        }

        CurrentWeatherResponse response = this.restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/current.json")
                        .queryParam("key", wheatherApiKey)
                        .queryParam("q", wbgtParameter.city())
                        .build())
                .retrieve()
                .body(CurrentWeatherResponse.class);

        return Optional.ofNullable(response);
    }

}
