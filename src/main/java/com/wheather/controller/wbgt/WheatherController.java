package com.wheather.controller.wbgt;

import com.wheather.dto.wbgt.WbgtParameterDTO;

import com.wheather.dto.wheatherapi.CurrentWeatherResponse;
import com.wheather.interfaceimpl.WheatherAPInterface;
import com.wheather.response.exception.WeatherNotFoundException;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;


@Log4j2
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/wheatherdata")
@Tag(name = "Wheather data info")
public class WheatherController {

    private final WheatherAPInterface wheatherAPInterface;

    @PostMapping(value = "/", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public CurrentWeatherResponse calculateWbgt(
            @Valid
            @RequestBody
            WbgtParameterDTO wbgtParameter){

        return wheatherAPInterface.getcurrentWheatherData(wbgtParameter)
                .orElseThrow(() -> new WeatherNotFoundException(
                        "Geen weergegevens gevonden voor stad: " + wbgtParameter.city()
                ));
    }

}
