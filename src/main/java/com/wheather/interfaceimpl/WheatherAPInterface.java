package com.wheather.interfaceimpl;

import com.wheather.dto.wheatherapi.CurrentWeatherResponse;

import java.util.Optional;

public interface WheatherAPInterface {
    Optional<CurrentWeatherResponse> getcurrentWheatherData(String city);
}
