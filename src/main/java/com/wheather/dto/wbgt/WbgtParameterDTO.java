package com.wheather.dto.wbgt;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;
import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.io.Serial;
import java.io.Serializable;

@Builder
@Jacksonized
@Schema(
        name = "WbgtParameterDTO",
        description = "Input parameters required to execute a thermal workload calculation for a targeted municipality."
)
public record WbgtParameterDTO(

        @Schema(
                description = "Name of the target city mapped within the geographic service index.",
                minLength = 2, maxLength = 50,
                pattern = "^[A-Za-z\\s\\-]+$",
                example = "Diepenbeek"
        )
        @NotNull(message = "City identifier is mandatory.")
        @Size(min = 2, max = 50, message = "City name must be between 2 and 50 characters.")
        @Pattern(regexp = "^[A-Za-z\\s\\-]+$", message = "City name contains illegal or unsafe characters.")
        String city,

        @Schema(
                description = "Flag indicating direct solar radiation exposure. Use true for outdoors in sun, false for indoor/shaded.",
                example = "true"
        )
        @NotNull(message = "Zon-indicator is verplicht")
        boolean met_zon
) implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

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
