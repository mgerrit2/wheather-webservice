package com.wheather.interfaceimpl;

import com.wheather.dto.wbgt.WbgtParameter;
import com.wheather.service.wbgt.GeoLocatie;
import org.springframework.web.client.RestClient;

public interface WbgtServiceInterface {
    void WheatherAPIService(RestClient.Builder restClientBuilder);
    WbgtParameter getWbgtParameters(GeoLocatie geoLocatie);
}
