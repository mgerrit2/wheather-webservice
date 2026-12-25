package com.wheather.exceptions;

import java.util.Map;


import com.wheather.response.exception.WeatherNotFoundException;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;

import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;

@Log4j2
@RestControllerAdvice
public class GlobalExceptionHandler {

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

}