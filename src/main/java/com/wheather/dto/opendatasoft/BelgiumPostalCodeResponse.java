package com.wheather.dto.opendatasoft;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record BelgiumPostalCodeResponse(
        @JsonProperty("total_count") int totalCount,
        List<BelgiumPostalCode> results
) {

    public BelgiumPostalCodeResponse {
        results = results == null ? List.of() : List.copyOf(results);
    }

    public record BelgiumPostalCode(
            String postcode,
            @JsonProperty("mun_code") String munCode,
            @JsonProperty("mun_name_nl") String munNameNl,
            @JsonProperty("prov_name_nl") String provNameNl
    ) {}
}