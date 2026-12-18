package com.wheather.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.wheather.dto.wbgt.WbgtParameter;
import com.wheather.dto.wbgt.WbgtParameterDTO;
import com.wheather.service.wbgt.GeoLocatie;
import com.wheather.service.wheatherapi.WheatherAPIService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
class WheatherAPIServiceIT {

    @Autowired
    private WheatherAPIService service;

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        String envKey = System.getenv("WEATHERAPI_KEY");
        registry.add("WEATHERAPI_KEY", () ->
                (envKey == null || envKey.isBlank()) ? "test-weatherapi-key" : envKey);
    }

    @Test
    void contextLoads_andInjectsService() {
        assertThat(service).isNotNull();
    }

    @Test
    void getWbgtParameters_liveCall_whenImplemented() {

        var result = service.getcurrentWheatherData(new WbgtParameterDTO("Diepenbeek",false));

        assertThat(result).isNull();
    }
}
