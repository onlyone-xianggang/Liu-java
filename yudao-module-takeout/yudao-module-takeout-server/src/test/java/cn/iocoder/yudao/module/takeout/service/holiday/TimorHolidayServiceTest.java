package cn.iocoder.yudao.module.takeout.service.holiday;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimorHolidayServiceTest {

    @Test
    void parseYear_holidayTrueIsClosed_makeupFalseIsOpen() {
        String json = """
                {"code":0,"holiday":{"10-01":{"holiday":true,"name":"国庆节"},"10-10":{"holiday":false,"name":"国庆调休"}}}
                """;
        Map<LocalDate, Boolean> map = TimorHolidayService.parseYear(2026, json);
        assertTrue(map.get(LocalDate.of(2026, 10, 1)));
        assertEquals(Boolean.FALSE, map.get(LocalDate.of(2026, 10, 10)));
    }

}
