package com.wheather.exceptions;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;


import com.wheather.response.exception.WeatherNotFoundException;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;

import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

/**
 * Centralized REST exception handler translating upstream weather errors,
 * request/method validation failures, and unexpected exceptions into HTTP
 * responses.
 */
@Log4j2
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles HTTP 429 rate-limit responses from the upstream weather provider.
     *
     * @param ex rate-limit exception thrown by the REST client
     * @return HTTP 503 response with a generic retry message
     */
    @ExceptionHandler(HttpClientErrorException.TooManyRequests.class)
    public ResponseEntity<Map<String, String>> handleRateLimit(HttpClientErrorException.TooManyRequests ex) {

        Throwable cause = ex;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }

        if(log.isErrorEnabled()) {
            log.error("ROOT CAUSE: {} - {}", cause.getClass().getName(), cause.getMessage());
        }

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", "Weather provider rate limit exceeded. Please try again later."));
    }

    /**
     * Handles missing weather data errors for a requested location.
     *
     * @param ex domain exception indicating weather data was not found
     * @return HTTP 404 response containing the exception message or a default fallback
     */
    @ExceptionHandler(WeatherNotFoundException.class)
    public ResponseEntity<Map<String, String>>  handleWeatherNotFound(WeatherNotFoundException ex) {


        Throwable cause = ex;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }

        if(log.isErrorEnabled()) {
            log.error("ROOT CAUSE: {} - {}", cause.getClass().getName(), cause.getMessage());
        }


        String message = ex.getMessage() != null ? ex.getMessage() : "Weather data not found";
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", message));

    }

    /**
     * Handles Spring MVC method-parameter and controller validation failures
     * (for example, {@code @Pattern} on {@code @RequestParam} or {@code @PathVariable}).
     *
     * @param ex validation exception containing per-parameter results
     * @return HTTP 400 {@link ProblemDetail} with an {@code errors} map keyed by parameter name
     */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ProblemDetail> handleMethodValidation(HandlerMethodValidationException ex) {
        Map<String, String> errors = new LinkedHashMap<>();

        ex.getParameterValidationResults().forEach(result -> {
            String paramName = result.getMethodParameter().getParameterName();
            String message = result.getResolvableErrors().stream()
                    .map(MessageSourceResolvable::getDefaultMessage)
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining("; "));
            errors.put(paramName != null ? paramName : "parameter", message);
        });

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Validation failure");
        problem.setProperty("errors", errors);
        return ResponseEntity.badRequest().body(problem);
    }


    /**
     * Catch-all handler for unhandled exceptions to avoid leaking stack traces to clients.
     *
     * @param ex unhandled exception
     * @return HTTP 500 {@link ProblemDetail} with the exception message
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleAny(Exception ex) {
        log.error("Unhandled exception [{}]", ex.getClass().getName(), ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problem);
    }

}