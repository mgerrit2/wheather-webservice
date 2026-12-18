package com.wheather.interfaceimpl;

import com.wheather.dto.wbgt.WbgtParameterDTO;
import com.wheather.dto.wheatherapi.CurrentWeatherResponse;
import com.wheather.service.wbgt.GeoLocatie;

public interface WheatherAPInterface {
    CurrentWeatherResponse getWbgtParameters(GeoLocatie geoLocatie);
    CurrentWeatherResponse  getcurrentWheatherData(WbgtParameterDTO wbgtParameter);
}
