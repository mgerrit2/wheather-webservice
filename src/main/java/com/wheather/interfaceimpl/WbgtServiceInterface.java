package com.wheather.interfaceimpl;


import com.wheather.dto.wbgt.WbgtParameterDTO;
import com.wheather.dto.wbgt.WbgtResonse;

import java.util.Optional;

public interface WbgtServiceInterface {
    Optional<WbgtResonse> getWbgtData(WbgtParameterDTO wbgtParameter);
    Optional<WbgtResonse> getWbgtData(WbgtParameterDTO wbgtParameter, String language);
}
