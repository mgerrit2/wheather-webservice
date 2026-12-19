package com.wheather.controller;

import com.wheather.controller.wbgt.WheatherController;
import com.wheather.dto.wbgt.WbgtParameterDTO;
import com.wheather.dto.wheatherapi.CurrentWeatherResponse;
import com.wheather.interfaceimpl.WheatherAPInterface;
import com.wheather.response.exception.WeatherNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WheatherController.class)
@WithMockUser
class WheatherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private WheatherAPInterface wheatherAPInterface;

    @Test
    void calculateWbgtReturnsOkWhenServiceReturnsWeatherData() throws Exception {
        WbgtParameterDTO request = new WbgtParameterDTO("Diepenbeek", true);
        CurrentWeatherResponse response = createSampleResponse();

        when(wheatherAPInterface.getcurrentWheatherData(any(WbgtParameterDTO.class)))
                .thenReturn(Optional.of(response));

        mockMvc.perform(post("/api/v1/wheatherdata/")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(response)));

        verify(wheatherAPInterface).getcurrentWheatherData(any(WbgtParameterDTO.class));
        verifyNoMoreInteractions(wheatherAPInterface);
    }

    @Test
    void calculateWbgtThrowsWeatherNotFoundWhenOptionalIsEmpty() throws Exception {
        WbgtParameterDTO request = new WbgtParameterDTO("OnbekendeStad", false);

        when(wheatherAPInterface.getcurrentWheatherData(any(WbgtParameterDTO.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(post("/api/v1/wheatherdata/")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(result -> {
                    Throwable resolved = result.getResolvedException();
                    if (!(resolved instanceof WeatherNotFoundException)) {
                        throw new AssertionError("Expected WeatherNotFoundException, got: " + resolved);
                    }
                });

        verify(wheatherAPInterface).getcurrentWheatherData(any(WbgtParameterDTO.class));
        verifyNoMoreInteractions(wheatherAPInterface);
    }

    @Test
    void calculateWbgtRejectsInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/v1/wheatherdata/")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(wheatherAPInterface);
    }

    private CurrentWeatherResponse createSampleResponse() {
        return new CurrentWeatherResponse(
                mock(CurrentWeatherResponse.LocationDto.class),
                mock(CurrentWeatherResponse.CurrentDto.class)
        );
    }
}