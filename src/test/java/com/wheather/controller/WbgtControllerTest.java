package com.wheather.controller;

import com.wheather.controller.wbgt.WbgtController;
import com.wheather.dto.wbgt.WbgtParameterDTO;
import com.wheather.dto.wbgt.WbgtResonse;
import com.wheather.service.wbgt.WbgtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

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
    private WbgtService wbgtService;

    @Test
    void calculateWbgtReturnsOkAndDelegatesToService() throws Exception {
        WbgtParameterDTO requestDto = createValidRequestDto();
        WbgtResonse expectedResponse = createSampleResponse();

        when(wbgtService.calculate(any(WbgtParameterDTO.class))).thenReturn(expectedResponse);

        mockMvc.perform(post("/api/v1/wbgt/calculate")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(expectedResponse)));

        verify(wbgtService).calculate(any(WbgtParameterDTO.class));
        verifyNoMoreInteractions(wbgtService);
    }

    @Test
    void calculateWbgtRejectsInvalidPayload() throws Exception {
        String invalidPayload = "{}";

        mockMvc.perform(post("/api/v1/wbgt/calculate")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(wbgtService);
    }

    private WbgtParameterDTO createValidRequestDto() {
        return new WbgtParameterDTO("Diepenbeek", true);
    }

    private WbgtResonse createSampleResponse() {
        return new WbgtResonse(22.5, "Moderate", "Normal workload", "Drink water regularly", "Europe/Brussels");
    }
}