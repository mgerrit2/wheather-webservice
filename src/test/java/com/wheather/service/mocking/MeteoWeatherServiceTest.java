package com.wheather.service.mocking;

import com.wheather.dto.wbgt.WbgtParameter;
import com.wheather.service.meteo.MeteoWeatherService;
import com.wheather.service.wbgt.GeoLocatie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@ExtendWith(MockitoExtension.class)
class MeteoWeatherServiceTest {

    private static final double DELTA = 1e-4;

    @Mock
    private GeoLocatie geoLocatie;

    private MockRestServiceServer mockServer;
    private MeteoWeatherService service;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        this.mockServer = MockRestServiceServer.bindTo(builder).build();
        this.service = new MeteoWeatherService(builder);
    }

    @Test
    void getWbgtParametersCalculatesSunnyBolTempAndCappedRadiationBonus() {
        when(geoLocatie.getLatitude()).thenReturn(50.91);
        when(geoLocatie.getLongitude()).thenReturn(5.42);
        when(geoLocatie.getTimezone()).thenReturn("Europe/Brussels");

        String responseJson = """
                {
                  "current": {
                    "temperature_2m": 25.0,
                    "relative_humidity_2m": 60.0,
                    "shortwave_radiation": 1200.0
                  }
                }
                """;

        mockServer.expect(requestTo(allOf(
                        containsString("https://api.open-meteo.com/v1/forecast"),
                        containsString("latitude=50.91"),
                        containsString("longitude=5.42"),
                        containsString("current=temperature_2m,relative_humidity_2m,shortwave_radiation"),
                        containsString("timezone=Europe/Brussels")
                )))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

        WbgtParameter result = service.getWbgtParameters(geoLocatie);

        assertThat(result.lucht_temperatuur()).isCloseTo(25.0, within(DELTA));
        assertThat(result.met_zon()).isTrue();
        // 1200.0 / 60.0 = 20.0, capped at 15.0 -> 25.0 + 15.0 = 40.0
        assertThat(result.bol_temperatuur()).isCloseTo(40.0, within(DELTA));
        assertThat(result.vocht_temperatuur()).isBetween(15.0, 25.0);
        mockServer.verify();
    }

    @Test
    void getWbgtParametersSetsMetZonFalseWhenRadiationAtOrBelowThreshold() {
        when(geoLocatie.getLatitude()).thenReturn(50.91);
        when(geoLocatie.getLongitude()).thenReturn(5.42);
        when(geoLocatie.getTimezone()).thenReturn("Europe/Brussels");

        String responseJson = """
                {
                  "current": {
                    "temperature_2m": 12.0,
                    "relative_humidity_2m": 80.0,
                    "shortwave_radiation": 100.0
                  }
                }
                """;

        mockServer.expect(requestTo(containsString("https://api.open-meteo.com/v1/forecast")))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

        WbgtParameter result = service.getWbgtParameters(geoLocatie);

        assertThat(result.lucht_temperatuur()).isCloseTo(12.0, within(DELTA));
        assertThat(result.met_zon()).isFalse();
        assertThat(result.bol_temperatuur()).isCloseTo(12.0, within(DELTA));
        mockServer.verify();
    }

    @Test
    void getWbgtParametersThrowsWhenCurrentDataIsMissing() {
        when(geoLocatie.getLatitude()).thenReturn(50.91);
        when(geoLocatie.getLongitude()).thenReturn(5.42);
        when(geoLocatie.getTimezone()).thenReturn("Europe/Brussels");

        mockServer.expect(requestTo(containsString("https://api.open-meteo.com/v1/forecast")))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> service.getWbgtParameters(geoLocatie))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Kon geen weerdata ophalen van Open-Meteo");
        mockServer.verify();
    }
}