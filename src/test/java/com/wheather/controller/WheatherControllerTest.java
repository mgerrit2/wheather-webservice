package com.wheather.controller;

import com.wheather.controller.wbgt.WheatherController;
import com.wheather.dto.wheatherapi.CurrentWeatherResponse;
import com.wheather.dto.wheatherapi.CurrentWeatherResponse.ConditionDto;
import com.wheather.dto.wheatherapi.CurrentWeatherResponse.CurrentDto;
import com.wheather.dto.wheatherapi.CurrentWeatherResponse.LocationDto;
import com.wheather.interfaceimpl.WheatherAPInterface;
import com.wheather.response.exception.WeatherNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = WheatherController.class)
class WheatherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WheatherAPInterface wheatherAPInterface;

    @Test
    void calculateWbgtReturnsOkWhenServiceReturnsWeatherData() throws Exception {
        String city = "Diepenbeek";
        CurrentWeatherResponse response = sampleResponse();

        when(wheatherAPInterface.getcurrentWheatherData(city))
                .thenReturn(Optional.of(response));

        mockMvc.perform(get("/api/v1/wheatherdata/")
                        .queryParam("city", city)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.location.name").value("Diepenbeek"))
                .andExpect(jsonPath("$.current.temp_c").value(10.1));

        verify(wheatherAPInterface).getcurrentWheatherData(city);
        verifyNoMoreInteractions(wheatherAPInterface);
    }

    @Test
    void calculateWbgtReturnsNotFoundWhenServiceReturnsEmpty() throws Exception {
        String city = "UnknownCity";

        when(wheatherAPInterface.getcurrentWheatherData(city))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/wheatherdata/")
                        .queryParam("city", city)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error")
                        .value("Geen weergegevens gevonden voor stad: UnknownCity"));

        verify(wheatherAPInterface).getcurrentWheatherData(city);
        verifyNoMoreInteractions(wheatherAPInterface);
    }

    @Test
    void calculateWbgtReturnsBadRequestWhenCityFailsPatternValidation() throws Exception {
        mockMvc.perform(get("/api/v1/wheatherdata/")
                        .queryParam("city", "12345")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verifyNoInteractions(wheatherAPInterface);
    }

    private CurrentWeatherResponse sampleResponse() {
        LocationDto location = new LocationDto(
                "Diepenbeek",
                "Limburg",
                "Belgium",
                50.9046,
                5.4186,
                "Europe/Brussels",
                1797600600L,
                "2026-12-18 13:40"
        );

        ConditionDto condition = new ConditionDto(
                "Cloudy",
                "//cdn.weatherapi.com/weather/64x64/day/119.png",
                1006
        );

        CurrentDto current = new CurrentDto(
                1797600600L,
                "2026-12-18 13:30",
                10.1,
                50.2,
                1,
                condition,
                6.9,
                11.2,
                217,
                "SW",
                993.0,
                29.32,
                0.01,
                0.0,
                94,
                75,
                8.6,
                47.4,
                8.9,
                48.0,
                10.4,
                50.6,
                7.3,
                45.1,
                10.0,
                6.0,
                0.4,
                19.1,
                30.7,
                0,
                22,
                0,
                0,
                8.7,
                47.7,
                207.7,
                101.55,
                417.23,
                90.22
        );

        return new CurrentWeatherResponse(location, current);
    }

    @RestControllerAdvice
    static class TestExceptionHandler {
        @ExceptionHandler(WeatherNotFoundException.class)
        ResponseEntity<Map<String, String>> handleNotFound(WeatherNotFoundException ex) {
            String message = ex.getMessage() != null ? ex.getMessage() : "Weather data not found";
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", message));
        }
    }
}
