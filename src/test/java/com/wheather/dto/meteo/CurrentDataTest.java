package com.wheather.dto.meteo;


import com.wheather.dto.meteo.CurrentData;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class CurrentDataTest {

    private static final double DELTA = 1e-6;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void recordAccessorsReturnExpectedValues() {
        CurrentData data = new CurrentData(18.5, 65.0, 420.25);

        assertThat(data.temperature2m()).isCloseTo(18.5, within(DELTA));
        assertThat(data.relativeHumidity2m()).isCloseTo(65.0, within(DELTA));
        assertThat(data.shortwaveRadiation()).isCloseTo(420.25, within(DELTA));
    }

    @Test
    void deserializesFromSnakeCaseJsonProperties() throws Exception {
        String json = """
                {
                  "temperature_2m": 14.2,
                  "relative_humidity_2m": 78.5,
                  "shortwave_radiation": 215.0
                }
                """;

        CurrentData data = objectMapper.readValue(json, CurrentData.class);

        assertThat(data.temperature2m()).isCloseTo(14.2, within(DELTA));
        assertThat(data.relativeHumidity2m()).isCloseTo(78.5, within(DELTA));
        assertThat(data.shortwaveRadiation()).isCloseTo(215.0, within(DELTA));
    }

    @Test
    void serializesToSnakeCaseJsonProperties() throws Exception {
        CurrentData data = new CurrentData(21.0, 55.5, 610.75);

        String json = objectMapper.writeValueAsString(data);

        assertThat(json)
                .contains("\"temperature_2m\":21.0")
                .contains("\"relative_humidity_2m\":55.5")
                .contains("\"shortwave_radiation\":610.75");
    }

    @Test
    void equalsAndHashCodeFollowRecordContract() {
        CurrentData first = new CurrentData(16.0, 70.0, 300.0);
        CurrentData second = new CurrentData(16.0, 70.0, 300.0);
        CurrentData different = new CurrentData(17.0, 70.0, 300.0);

        assertThat(first)
                .isEqualTo(second)
                .hasSameHashCodeAs(second)
                .isNotEqualTo(different);
        assertThat(first.toString()).contains("16.0", "70.0", "300.0");
    }
}
