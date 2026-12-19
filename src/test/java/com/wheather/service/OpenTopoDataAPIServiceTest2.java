package com.wheather.service;

import com.wheather.service.opentopodata.OpenTopoDataAPIService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assumptions.assumeTrue;


@SpringBootTest
class OpenTopoDataAPIServiceTest2 {

    @Autowired
    private OpenTopoDataAPIService service;

    @Test
    void getOpenTopoData_liveCall_returnsDiepenbeekData() {

        var result = service.getElevation(50.9056,5.4186);

        Assertions.assertNotNull(result);
    }

}