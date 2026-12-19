package com.wheather.service;

import com.wheather.dto.wbgt.WbgtParameterDTO;
import com.wheather.service.wbgt.WbgtServiceWheatherAPI;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.junit.jupiter.api.Assumptions.assumeTrue;


@SpringBootTest
class WbgtServiceWheatherAPISpringBootTest {

    @Autowired
    private WbgtServiceWheatherAPI service;


    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        String envKey = System.getenv("WEATHERAPI_KEY");
        registry.add("WEATHERAPI_KEY", () ->
                (envKey == null || envKey.isBlank()) ? "test-weatherapi-key" : envKey);
    }

    @Test
    @Disabled("Live WeatherAPI call requires a valid external API key and network access")
    void getCurrentWeatherData_liveCall_returnsDiepenbeekData() {
        String envKey = System.getenv("WEATHERAPI_KEY");
        assumeTrue(envKey != null && !envKey.isBlank(),
                "Skipping live WeatherAPI test: WEATHERAPI_KEY is not set");

        var result = service.getWbgtData(new WbgtParameterDTO("Diepenbeek", true));

        Assertions.assertNotNull(result);
    }

}