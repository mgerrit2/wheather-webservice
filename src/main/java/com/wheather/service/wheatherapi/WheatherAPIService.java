package com.wheather.service.wheatherapi;

import com.wheather.dto.wbgt.WbgtParameterDTO;
import com.wheather.dto.wheatherapi.CurrentWeatherResponse;
import com.wheather.dto.wheatherapi.WeatherApiHistoryResponse;
import com.wheather.interfaceimpl.WheatherAPInterface;
import com.wheather.service.wbgt.GeoLocatie;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Log4j2
@Service
public class WheatherAPIService implements WheatherAPInterface {

    private final RestClient restClient;

    @Value("${WEATHERAPI_KEY}")
    private String WEATHERAPI_KEY;

    public WheatherAPIService(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.baseUrl("https://api.weatherapi.com/v1").build();
    }


    @Override
    public CurrentWeatherResponse getWbgtParameters(GeoLocatie geoLocatie) {

        CurrentWeatherResponse response = this.restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/current.json")
                        .queryParam("key",WEATHERAPI_KEY)
                        .queryParam("q", "London")
                        .build())
                .retrieve()
                .body(CurrentWeatherResponse.class);



        var current = response;

        return response;
    }

    public CurrentWeatherResponse  getcurrentWheatherData(WbgtParameterDTO wbgtParameter) {
        return this.restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/current.json")
                        .queryParam("key",WEATHERAPI_KEY)
                        .queryParam("q", wbgtParameter.city())
                        .build())
                .retrieve()
                .body(CurrentWeatherResponse.class);
    }

}
