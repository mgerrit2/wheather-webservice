package com.wheather.exceptions;

import java.util.Map;


import com.wheather.response.exception.WeatherNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;

import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(HttpClientErrorException.TooManyRequests.class)
    public ResponseEntity<Map<String, String>> handleRateLimit(HttpClientErrorException.TooManyRequests ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", "Weather provider rate limit exceeded. Please try again later."));
    }

    @ExceptionHandler(WeatherNotFoundException.class)
    public ResponseEntity<Map<String, String>>  handleWeatherNotFound(WeatherNotFoundException ex) {
        String message = ex.getMessage() != null ? ex.getMessage() : "Weather data not found";
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", message));
    }

}