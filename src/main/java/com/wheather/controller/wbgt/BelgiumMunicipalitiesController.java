package com.wheather.controller.wbgt;

import com.wheather.dto.opendatasoft.BelgiumMunicipalityResponse;
import com.wheather.dto.opendatasoft.BelgiumPostalCodeResponse;
import com.wheather.service.belgium.municipality.BelgiumMunicipalityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Log4j2
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/municipality")
@Tag(
        name = "Belgium municipalities",
        description = "Endpoints for searching cached Belgian municipality records by province, municipality code, or name, with ProblemDetail error responses."
)
public class BelgiumMunicipalitiesController {

    private final BelgiumMunicipalityService BelgiumMunicipalitySv;

    @Operation(
            summary = "Search Belgian municipalities",
            description = "Filters cached Belgian municipality records by province, municipality code, or name."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Matching municipalities retrieved",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = BelgiumMunicipalityResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid query parameter",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No municipality records available",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal Server Error",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "502",
                    description = "Upstream OpenDataSoft municipality service error",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "default",
                    description = "Unexpected Error",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)
                    )
            )
    })
    @GetMapping
    public ResponseEntity<BelgiumPostalCodeResponse> getMunicipality(
            @Parameter(description = "Dutch province name or pattern", example = "Limburg")
            @RequestParam(required = false)
            String province,

            @Parameter(description = "Municipality code", example = "73015")
            @RequestParam(required = false)
            String code,

            @Parameter(description = "Dutch municipality name or LIKE pattern", example = "Hasselt")
            @RequestParam(required = false)
            String name
    ) {

        return BelgiumMunicipalitySv.filter(province, code, name)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
