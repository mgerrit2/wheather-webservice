package com.wheather.dto.wbgt;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;
import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

@Builder
@Jacksonized
@Schema(
        name = "WbgtResponse",
        description = "Output payload conveying calculated thermal indices, risk tiers, and operational safety boundaries."
)
public record WbgtResonse(

        @Schema(description = "Calculated Wet Bulb Globe Temperature index in degrees Celsius.", minimum = "-50.0", maximum = "60.0", example = "28.45")
        @Min(-50) @Max(60)
        Double temperature,

        @Schema(description = "Semicolon-separated operational workload categories with relevant time limits.", maxLength = 250, example = "Light Work;Moderate Work: 50 min work / 10 min rest")
        @Size(max = 250)
        String type_of_work,

        @Schema(description = "Qualitative climate hazard assessment tier.", maxLength = 50, example = "Moderate Threat")
        @Size(max = 50)
        String risk_assessment,

        @Schema(description = "Standardized color tag mapping directly to institutional alert flags.", maxLength = 15, example = "green")
        @Size(max = 15)
        String flag_color,

        @Schema(description = "Detailed multi-line operational action steps and hydration instructions.", maxLength = 1000, example = "Ensure mandatory water breaks every 20 minutes.")
        @Size(max = 1000)
        String Operational_Action_Plan
) {

    /**
     * Genereert een multi-line string-representatie van het token object via reflectie.
     * Elk veld wordt overzichtelijk op een nieuwe regel geprint in de logs.
     *
     * @return Multi-line geformatteerde string van de token metagegevens.
     */
    @Override
    public String toString() {
        return new ReflectionToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .toString();
    }

}
