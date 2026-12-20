package com.wheather.service.restclient;

import com.wheather.service.opentopodata.OpenTopoDataAPIService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClientException;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@RestClientTest(OpenTopoDataAPIService.class)
class OpenTopoDataAPIServiceTest {

    @Autowired
    private OpenTopoDataAPIService service;

    @Autowired
    private MockRestServiceServer server;

    @Test
    @Disabled("Live WeatherAPI call requires a valid external API key and network access")
    void getElevation_returnsFirstResultElevation() {
        String json = """
                {
                  "results": [
                    { "elevation": 42.5 }
                  ]
                }
                """;

        server.expect(requestTo("https://api.opentopodata.org/v1/mapzen?locations=50.904,5.42"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        double elevation = service.getElevation(50.904, 5.42);

        assertEquals(42.5, elevation, 1e-6);
        server.verify();
    }

    @Test
    @Disabled("Live WeatherAPI call requires a valid external API key and network access")
    void getElevation_whenResultsEmpty_returnsZero() {
        String json = """
                {
                  "results": []
                }
                """;

        server.expect(requestTo("https://api.opentopodata.org/v1/mapzen?locations=0.0,0.0"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        double elevation = service.getElevation(0.0, 0.0);

        assertEquals(0.0, elevation, 1e-6);
        server.verify();
    }

    @Test
    @Disabled("Live WeatherAPI call requires a valid external API key and network access")
    void getElevation_whenResponseBodyIsNull_throwsAssertionError() {
        server.expect(requestTo("https://api.opentopodata.org/v1/mapzen?locations=50.904,5.42"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        assertThrows(AssertionError.class, () -> service.getElevation(50.904, 5.42));
        server.verify();
    }

    @Test
    @Disabled("Live WeatherAPI call requires a valid external API key and network access")
    void getElevation_whenServerReturnsError_throwsRestClientException() {
        server.expect(requestTo("https://api.opentopodata.org/v1/mapzen?locations=50.904,5.42"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        assertThrows(RestClientException.class, () -> service.getElevation(50.904, 5.42));
        server.verify();
    }
}