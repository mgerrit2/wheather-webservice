package com.wheather.controller;

import com.wheather.controller.wbgt.WbgtController;
import com.wheather.dto.wbgt.WbgtParameterDTO;
import com.wheather.dto.wbgt.WbgtResonse;
import com.wheather.interfaceimpl.WbgtServiceInterface;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WbgtController.class)
@WithMockUser
class WbgtControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private WbgtServiceInterface wbgtService;

    @Test
    void calculateWbgtReturnsOkWhenServiceReturnsData() throws Exception {
        WbgtParameterDTO request = new WbgtParameterDTO("Diepenbeek", true);
        WbgtResonse response = new WbgtResonse(
                22.5,
                "Moderate",
                "Normal workload",
                "Drink water regularly",
                "Europe/Brussels"
        );

        when(wbgtService.getWbgtData(any(WbgtParameterDTO.class))).thenReturn(Optional.of(response));

        mockMvc.perform(post("/api/v1/wbgt/calculate")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(response)));

        verify(wbgtService).getWbgtData(any(WbgtParameterDTO.class));
        verifyNoMoreInteractions(wbgtService);
    }

    @Test
    void calculateWbgtThrowsWeatherNotFoundWhenOptionalIsEmpty() throws Exception {
        WbgtParameterDTO request = new WbgtParameterDTO("OnbekendeStad", false);

        when(wbgtService.getWbgtData(any(WbgtParameterDTO.class))).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/v1/wbgt/calculate")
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

        verify(wbgtService).getWbgtData(any(WbgtParameterDTO.class));
        verifyNoMoreInteractions(wbgtService);
    }

    @Test
    void calculateWbgtRejectsMalformedJson() throws Exception {
        mockMvc.perform(post("/api/v1/wbgt/calculate")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(wbgtService);
    }
}
