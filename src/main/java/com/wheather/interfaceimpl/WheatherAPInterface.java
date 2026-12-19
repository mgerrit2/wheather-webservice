package com.wheather.interfaceimpl;

import com.wheather.dto.wbgt.WbgtParameterDTO;
import com.wheather.dto.wheatherapi.CurrentWeatherResponse;

import java.util.Optional;

public interface WheatherAPInterface {
    Optional<CurrentWeatherResponse> getcurrentWheatherData(WbgtParameterDTO wbgtParameter);
}
