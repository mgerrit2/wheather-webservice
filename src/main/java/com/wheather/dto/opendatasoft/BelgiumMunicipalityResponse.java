package com.wheather.dto.opendatasoft;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BelgiumMunicipalityResponse(

        @NotNull
        @Min(0)
        @Max(10_000)
        @Schema(description = "Total number of matching municipality records", example = "581", minimum = "0", maximum = "10000")
        @JsonProperty("total_count")
        int totalCount,

        @NotNull
        @Valid
        @Size(min = 0, max = 1000)
        @ArraySchema(
                minItems = 0,
                maxItems = 1000,
                schema = @Schema(implementation = MunicipalityRecord.class)
        )
        List<MunicipalityRecord> results
) {
    public BelgiumMunicipalityResponse {
        results = results == null ? List.of() : List.copyOf(results);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @Schema(
            name = "MunicipalityRecord",
            description = "Single Belgian municipality entry with Dutch names and NIS code",
            additionalProperties = Schema.AdditionalPropertiesValue.FALSE
    )
    public record MunicipalityRecord(

            @NotNull
            @Size(min = 0, max = 10)
            @ArraySchema(
                    minItems = 0,
                    maxItems = 10,
                    schema = @Schema(
                            type = "string",
                            description = "Dutch municipality name(s)",
                            example = "Hasselt",
                            minLength = 1,
                            maxLength = 100,
                            pattern = "^[\\p{L}0-9\\s\\-'().]+$"
                    )
            )
            @JsonProperty("mun_name_nl")
            List<
                    @NotNull
                    @Size(min = 1, max = 100)
                    @Pattern(regexp = "^[\\p{L}0-9\\s\\-'().]+$")
                    String> munNameNl,

            @NotNull
            @Size(min = 0, max = 10)
            @ArraySchema(
                    minItems = 0,
                    maxItems = 10,
                    schema = @Schema(
                            type = "string",
                            description = "5-digit Belgian NIS municipality code",
                            example = "71022",
                            minLength = 5,
                            maxLength = 5,
                            pattern = "^[0-9]{5}$"
                    )
            )
            @JsonProperty("mun_code")
            List<
                    @NotNull
                    @Size(min = 5, max = 5)
                    @Pattern(regexp = "^[0-9]{5}$")
                    String> munCode,


            @NotNull
            @Size(min = 0, max = 10)
            @ArraySchema(
                    minItems = 0,
                    maxItems = 10,
                    schema = @Schema(
                            type = "string",
                            description = "Dutch province name(s)",
                            example = "Limburg",
                            minLength = 1,
                            maxLength = 100,
                            pattern = "^[\\p{L}\\s\\-]+$"
                    )
            )
            @JsonProperty("prov_name_nl")
            List<
                    @NotNull
                    @Size(min = 1, max = 100)
                    @Pattern(regexp = "^[\\p{L}\\s\\-]+$")
                    String> provNameNl
    ) {
        public MunicipalityRecord {
            munNameNl = munNameNl == null ? List.of() : List.copyOf(munNameNl);
            munCode = munCode == null ? List.of() : List.copyOf(munCode);
            provNameNl = provNameNl == null ? List.of() : List.copyOf(provNameNl);
        }
    }
}
