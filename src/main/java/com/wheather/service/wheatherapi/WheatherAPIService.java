package com.wheather.service.wheatherapi;

import com.wheather.dto.wbgt.WbgtParameterDTO;
import com.wheather.dto.wheatherapi.CurrentWeatherResponse;
import com.wheather.interfaceimpl.WheatherAPInterface;
import com.wheather.response.exception.WeatherNotFoundException;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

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


    @Cacheable(
            cacheNames = "WheatherData",
            key = "#city == null ? 'unknown' : #city.toLowerCase().trim()",
            unless = "#result == null"
    )
    public Optional<CurrentWeatherResponse> getcurrentWheatherData(String city) {

        try{
            if (StringUtils.isBlank(city)) {
                throw new WeatherNotFoundException("Stad (city) mag niet leeg zijn");
            }
            if (wheatherApiKey == null || wheatherApiKey.isBlank()) {
                throw new WeatherNotFoundException("WEATHERAPI_KEY is niet ingesteld");
            }

            CurrentWeatherResponse response = this.restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/current.json")
                            .queryParam("key", wheatherApiKey)
                            .queryParam("q", city)
                            .build())
                    .retrieve()
                    .body(CurrentWeatherResponse.class);

            return Optional.ofNullable(response);
        } catch (RestClientException ex) {
            throw new WeatherNotFoundException(ex.getMessage(),ex);
        }

    }

}
