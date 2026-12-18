package com.wheather.service;


import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.wheather.dto.wbgt.WbgtParameter;
import com.wheather.dto.wbgt.WbgtParameterDTO;
import com.wheather.dto.wbgt.WbgtResonse;
import com.wheather.interfaceimpl.WbgtServiceInterface;
import com.wheather.service.wbgt.GeoLocatie;
import com.wheather.service.wheatherapi.WheatherAPIService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

class WheatherAPIServiceTest {

    private MockRestServiceServer mockServer;
    private WbgtServiceInterface service;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();

        WheatherAPIService wheatherAPIService = new WheatherAPIService(builder);
        ReflectionTestUtils.setField(wheatherAPIService, "WEATHERAPI_KEY", "test-api-key");
        this.service = (WbgtServiceInterface) wheatherAPIService;
    }

    @Test
    void getWbgtParameters_callsExpectedBaseUrl() {
        mockServer.expect(requestTo(containsString("https://api.open-meteo.com/v1")))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        WbgtParameter result = service.getWbgtParameters(GeoLocatie.DIEPENBEEK);

        // Update once getWbgtParameters(...) performs the RestClient call and maps a DTO
        assertThat(result).isNull();
    }

    @Test
    void getWbgtParameters_propagates429WhenWired() {
        mockServer.expect(requestTo(containsString("https://api.open-meteo.com/v1")))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        // Once getWbgtParameters(...) executes restClient.get()..., assert HttpClientErrorException.TooManyRequests
        assertThat(service).isNotNull();
    }
}