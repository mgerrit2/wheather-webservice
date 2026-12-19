package com.wheather.utility;

import com.wheather.service.wbgt.GeoLocatie;
import org.junit.jupiter.api.Test;
import java.time.ZoneId;
import java.time.ZonedDateTime;

class BerekenZonneHoogteTest {

    @Test
    void getWbgtParameters_liveCall_whenImplemented() {

        var currrentdate = ZonedDateTime.now(ZoneId.of(GeoLocatie.DIEPENBEEK.getTimezone()));

        var hight = Utility.berekenZonneHoogte(GeoLocatie.DIEPENBEEK.getLatitude(),GeoLocatie.DIEPENBEEK.getLongitude(),currrentdate);

       System.out.println(hight);
    }
}
