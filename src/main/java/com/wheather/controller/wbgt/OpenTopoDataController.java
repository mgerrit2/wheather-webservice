package com.wheather.controller.wbgt;

import com.wheather.service.opentopodata.OpenTopoDataAPIService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Log4j2
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/elevation")
@Tag(
        name = "Elevation info",
        description = "Endpoints for retrieving ground elevation in meters from OpenTopoData for WGS84 latitude and longitude coordinates, with ProblemDetail error responses."
)
public class OpenTopoDataController {

    private final OpenTopoDataAPIService openTopoDataAPIService;


    /**
     * Returns ground elevation in meters for the requested WGS84 coordinates.
     *
     * Example: {@code GET /api/elevation?lat=50.904&lon=5.420}
     */
    @SuppressWarnings("java:S1710")
    @Operation(summary = "Get ground elevation", description = "Returns elevation in meters for WGS84 coordinates.")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Elevation retrieved",
                    content = @Content(schema = @Schema(implementation = ElevationResponse.class))
            ),
            @ApiResponse(
                    responseCode = "4XX",
                    description = "Client Error (e.g., Bad Request, Unauthorized, Not Found, Validation)",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal Server Error",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "502",
                    description = "Upstream elevation service error",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "default",
                    description = "Unexpected Error",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    @GetMapping
    public ResponseEntity<ElevationResponse> getElevation(
            @RequestParam(defaultValue = "50.904")
            @NotNull
            @DecimalMin(value = "-90.0")
            @DecimalMax(value = "90.0")
            double lat,

            @RequestParam(defaultValue = "5.420")
            @NotNull
            @DecimalMin(value = "-180.0")
            @DecimalMax(value = "180.0")
            double lon
    ) {

        if (lat < -90.0 || lat > 90.0 || lon < -180.0 || lon > 180.0) {
            return ResponseEntity.badRequest().build();
        }

        double elevationMeters = openTopoDataAPIService.getElevation(lat, lon);
        return ResponseEntity.ok(new ElevationResponse(lat, lon, elevationMeters));
    }

    public record ElevationResponse(double lat, double lon, double elevationMeters) {
    }


}