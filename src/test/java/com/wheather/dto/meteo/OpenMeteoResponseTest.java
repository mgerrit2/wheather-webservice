package com.wheather.dto.meteo;

import com.wheather.dto.meteo.CurrentData;
import com.wheather.dto.meteo.OpenMeteoResponse;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class OpenMeteoResponseTest {

    private static final double DELTA = 1e-6;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void recordAccessorReturnsNestedCurrentData() {
        CurrentData current = new CurrentData(17.5, 62.0, 350.0);
        OpenMeteoResponse response = new OpenMeteoResponse(current);

        assertThat(response.current()).isEqualTo(current);
        assertThat(response.current().temperature2m()).isCloseTo(17.5, within(DELTA));
    }

    @Test
    void deserializesNestedCurrentObjectFromJson() throws Exception {
        String json = """
                {
                  "current": {
                    "temperature_2m": 13.8,
                    "relative_humidity_2m": 81.0,
                    "shortwave_radiation": 140.5
                  }
                }
                """;

        OpenMeteoResponse response = objectMapper.readValue(json, OpenMeteoResponse.class);

        assertThat(response.current()).isNotNull();
        assertThat(response.current().temperature2m()).isCloseTo(13.8, within(DELTA));
        assertThat(response.current().relativeHumidity2m()).isCloseTo(81.0, within(DELTA));
        assertThat(response.current().shortwaveRadiation()).isCloseTo(140.5, within(DELTA));
    }

    @Test
    void serializesNestedCurrentObjectToJson() throws Exception {
        CurrentData current = new CurrentData(19.2, 58.0, 480.0);
        OpenMeteoResponse response = new OpenMeteoResponse(current);

        String json = objectMapper.writeValueAsString(response);

        assertThat(json)
                .contains("\"current\"")
                .contains("\"temperature_2m\":19.2")
                .contains("\"relative_humidity_2m\":58.0")
                .contains("\"shortwave_radiation\":480.0");
    }

    @Test
    void equalsAndHashCodeFollowRecordContract() {
        CurrentData currentA = new CurrentData(15.0, 70.0, 250.0);
        CurrentData currentB = new CurrentData(15.0, 70.0, 250.0);
        CurrentData currentDifferent = new CurrentData(16.0, 70.0, 250.0);

        OpenMeteoResponse first = new OpenMeteoResponse(currentA);
        OpenMeteoResponse second = new OpenMeteoResponse(currentB);
        OpenMeteoResponse different = new OpenMeteoResponse(currentDifferent);

        assertThat(first)
                .isEqualTo(second)
                .hasSameHashCodeAs(second)
                .isNotEqualTo(different);
        assertThat(first.toString()).contains("OpenMeteoResponse");
    }
}