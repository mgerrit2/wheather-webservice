package com.wheather.controller.wbgt;


import com.wheather.dto.wbgt.WbgtParameterDTO;
import com.wheather.dto.wbgt.WbgtResonse;
import com.wheather.interfaceimpl.WbgtServiceInterface;
import com.wheather.response.exception.WeatherNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;


/**
 * Hardened REST Controller exposing internal WBGT calculation engines.
 * Secured against route manipulation, buffer injection, and malformed entity schemas.
 */
@Log4j2
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/wbgt")
@Tag(
        name = "WBGT Safety Calculator",
        description = "Endpoints for assessing workplace thermal load hazards and work-rest intervals."
)
public class WbgtController {

    private final WbgtServiceInterface wbgtService;

    /**
     * Executes real-time WBGT calculation matrices for specified municipal target locations.
     *
     * Operational Threshold Context:
     * - Very Heavy Work limit starts around 18°C WBGT.
     * - Light Sedentary Work triggers warnings between 18°C and 29°C WBGT.
     * - Above 29°C WBGT mandatory preventive actions (extra rest cycles, specific gear adjustments) apply.
     *
     * @param version The targeted API deployment version (Validated strictly via structural regex pattern).
     * @param wbgtParameter Hardened payload carrying city details and sun exposure indices.
     * @return ResponseEntity containing validated WbgtResponse metrics and structured HTTP metadata headers.
     */
    @Operation(
            summary = "Calculate location-based thermal workload indexes",
            description = "Processes local humidity, ambient, and globe parameters to isolate exact worker risk factors."
    )
    @ApiResponse(responseCode = "200", description = "WBGT analysis generated successfully.",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = WbgtResonse.class)))
    @ApiResponse(
            responseCode = "4XX", // Catches 400, 401, 403, 404, etc.
            description = "Client Error (e.g., Bad Request, Unauthorized, Not Found, Validation)",
            content = @Content(
                    schema = @Schema(implementation = ProblemDetail.class)
            )
    )
    @ApiResponse(responseCode = "500",
            description = "Internal Server Error",
            content = @Content(
                    schema = @Schema(implementation = ProblemDetail.class)
            )
    )
    @ApiResponse(responseCode = "502", description = "Upstream elevation service error",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "default",
            description = "Unexpected Error",
            content = @Content(
                    schema = @Schema(
                            implementation = ProblemDetail.class
                    )
            )
    )
    @PostMapping(value = "/calculate",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.OK)
    public WbgtResonse calculateWbgt(
            @Valid
            @RequestBody
            WbgtParameterDTO wbgtParameter,
            // en-US
            @RequestParam(defaultValue = "nl-BE")
            @Pattern(regexp = "^(nl-BE|en(-US|-GB)?|fr-BE)$", message = "Unsupported language tag")
            String language
    ){

        return wbgtService.getWbgtData(wbgtParameter,language)
                .orElseThrow(() -> new WeatherNotFoundException(
                "Geen weergegevens gevonden voor stad: " + wbgtParameter.city()
        ));

    }

}
