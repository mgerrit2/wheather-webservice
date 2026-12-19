package com.wheather.controller;

import com.wheather.controller.wbgt.OpenTopoDataController;
import com.wheather.service.opentopodata.OpenTopoDataAPIService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OpenTopoDataController.class)
@WithMockUser
class OpenTopoDataControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OpenTopoDataAPIService openTopoDataAPIService;

    @Test
    void getElevationUsesDefaultsAndReturnsOk() throws Exception {
        when(openTopoDataAPIService.getElevation(50.904, 5.420)).thenReturn(62.5);

        mockMvc.perform(get("/api/v1/elevation")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.lat").value(50.904))
                .andExpect(jsonPath("$.lon").value(5.420))
                .andExpect(jsonPath("$.elevationMeters").value(62.5));

        verify(openTopoDataAPIService).getElevation(50.904, 5.420);
        verifyNoMoreInteractions(openTopoDataAPIService);
    }

    @Test
    void getElevationWithExplicitCoordinatesReturnsOk() throws Exception {
        when(openTopoDataAPIService.getElevation(51.17, 5.17)).thenReturn(24.0);

        mockMvc.perform(get("/api/v1/elevation")
                        .param("lat", "51.17")
                        .param("lon", "5.17")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lat").value(51.17))
                .andExpect(jsonPath("$.lon").value(5.17))
                .andExpect(jsonPath("$.elevationMeters").value(24.0));

        verify(openTopoDataAPIService).getElevation(51.17, 5.17);
        verifyNoMoreInteractions(openTopoDataAPIService);
    }

    @Test
    void getElevationRejectsOutOfRangeLatitude() throws Exception {
        mockMvc.perform(get("/api/v1/elevation")
                        .param("lat", "95.0")
                        .param("lon", "5.17"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(openTopoDataAPIService);
    }

    @Test
    void getElevationRejectsOutOfRangeLongitude() throws Exception {
        mockMvc.perform(get("/api/v1/elevation")
                        .param("lat", "51.17")
                        .param("lon", "-190.0"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(openTopoDataAPIService);
    }
}
