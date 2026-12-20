package com.wheather.controller.wbgt;

import com.wheather.dto.wbgt.WbgtParameterDTO;

import com.wheather.dto.wheatherapi.CurrentWeatherResponse;
import com.wheather.interfaceimpl.WheatherAPInterface;
import com.wheather.response.exception.WeatherNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;


@Log4j2
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/wheatherdata")
@Tag(name = "Wheather data info")
public class WheatherController {

    private final WheatherAPInterface wheatherAPInterface;

    @Operation(
            summary = "get wheather data",
            responses = {
                    @ApiResponse(responseCode = "200", description = "OK",
                            content = @Content(
                                    schema = @Schema(implementation = CurrentWeatherResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "4XX", // Catches 400, 401, 403, 404, etc.
                            description = "Client Error (e.g., Bad Request, Unauthorized, Not Found, Validation)",
                            content = @Content(
                                    schema = @Schema(implementation = ProblemDetail.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Internal Server Error",
                            content = @Content(
                                    schema = @Schema(
                                            implementation = ProblemDetail.class
                                    )
                            )
                    ),
                    @ApiResponse(responseCode = "502", description = "Upstream elevation service error",
                            content = @Content(
                                    schema = @Schema(implementation = ProblemDetail.class
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = "default",
                            description = "Unexpected Error",
                            content = @Content(
                                    schema = @Schema(
                                            implementation = ProblemDetail.class
                                    )
                            )
                    )
            })
    @GetMapping(value = "/", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public CurrentWeatherResponse calculateWbgt(
            @Parameter(
                    description = "Municipality",
                    example = "Diepenbeek",
                    schema = @Schema(
                            type = "string",
                            nullable = true,
                            minLength = 2,
                            maxLength = 100,
                            pattern = "^[\\p{L}\\p{M}]+(?:[ .'-’]+[\\p{L}\\p{M}]+)*$"
                    )
            )
            @RequestParam(required = true)
            @Nullable
            @Size(min = 2, max = 100)
            @Pattern(regexp = "^[\\p{L}\\p{M}]+(?:[ .'-’]+[\\p{L}\\p{M}]+)*$")
            String city
            ){

        return wheatherAPInterface.getcurrentWheatherData(city)
                .orElseThrow(() -> new WeatherNotFoundException(
                        "Geen weergegevens gevonden voor stad: " + city
                ));
    }

}
