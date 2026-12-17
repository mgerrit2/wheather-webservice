package com.wheather.dto.wbgt;


import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;

@Builder
@Jacksonized
public record WbgtParameter(

        @NotNull(message = "Vochttemperatuur is verplicht")
        @Min(value = -20, message = "Vochttemperatuur ligt buiten het realistische bereik")
        @Max(value = 60, message = "Vochttemperatuur ligt buiten het realistische bereik")
        Double vocht_temperatuur,

        @NotNull(message = "Boltemperatuur is verplicht")
        @Min(value = -20, message = "Boltemperatuur ligt buiten het realistische bereik")
        @Max(value = 100, message = "Boltemperatuur ligt buiten het realistische bereik")
        Double bol_temperatuur,

        @NotNull(message = "Luchttemperatuur is verplicht")
        @Min(value = -40, message = "Luchttemperatuur ligt buiten het realistische bereik")
        @Max(value = 60, message = "Luchttemperatuur ligt buiten het realistische bereik")
        Double lucht_temperatuur,

        @NotNull(message = "Zon-indicator is verplicht")
        boolean met_zon

) {
    // Compacte constructor voor extra business-logica validatie (voldoet aan 42Crunch Defense-in-Depth)
    public WbgtParameter {
        if (vocht_temperatuur != null && lucht_temperatuur != null && vocht_temperatuur > lucht_temperatuur) {
            throw new IllegalArgumentException("De natuurlijke vochtigheidstemperatuur kan niet hoger zijn dan de werkelijke luchttemperatuur.");
        }
    }
}
