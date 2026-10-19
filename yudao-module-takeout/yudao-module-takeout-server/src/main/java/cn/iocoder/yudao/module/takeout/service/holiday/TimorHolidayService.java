package cn.iocoder.yudao.module.takeout.service.holiday;

import cn.hutool.http.HttpRequest;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.takeout.framework.order.config.TakeoutOrderProperties;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * 接入 Timor 节假日年历（含调休）。失败时仅按「周日休息」降级。
 */
@Service
@Slf4j
public class TimorHolidayService implements HolidayService {

    private static final String REDIS_KEY = "takeout:holiday:year:";

    @Resource
    private TakeoutOrderProperties takeoutOrderProperties;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public boolean isClosedDay(LocalDate date) {
        Map<LocalDate, Boolean> yearMap = loadYear(date.getYear());
        Boolean marked = yearMap.get(date);
        if (marked != null) {
            return marked;
        }
        return date.getDayOfWeek() == DayOfWeek.SUNDAY;
    }

    private Map<LocalDate, Boolean> loadYear(int year) {
        String key = REDIS_KEY + year;
        try {
            String cached = stringRedisTemplate.opsForValue().get(key);
            if (cached != null && !cached.isBlank()) {
                return parseYear(year, cached);
            }
        } catch (Exception ex) {
            log.warn("[holiday] redis 读取失败 year={}", year, ex);
        }
        String body = fetchYear(year);
        if (body == null || body.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            stringRedisTemplate.opsForValue().set(key, body, Duration.ofHours(24));
        } catch (Exception ex) {
            log.warn("[holiday] redis 写入失败 year={}", year, ex);
        }
        return parseYear(year, body);
    }

    private String fetchYear(int year) {
        String url = takeoutOrderProperties.getHolidayYearUrl();
        if (url == null || url.isBlank()) {
            return null;
        }
        url = url.replace("{year}", String.valueOf(year));
        try {
            return HttpRequest.get(url).timeout(4000).execute().body();
        } catch (Exception ex) {
            log.warn("[holiday] 节假日接口失败 url={}", url, ex);
            return null;
        }
    }

    /**
     * holiday=true 休息；holiday=false 为调休上班。
     */
    static Map<LocalDate, Boolean> parseYear(int year, String json) {
        Map<LocalDate, Boolean> result = new HashMap<>();
        if (json == null || json.isBlank()) {
            return result;
        }
        try {
            JsonNode root = JsonUtils.parseTree(json);
            JsonNode holiday = root.get("holiday");
            if (holiday == null || !holiday.isObject()) {
                return result;
            }
            Iterator<Map.Entry<String, JsonNode>> fields = holiday.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                String mmdd = entry.getKey();
                if (mmdd == null || mmdd.length() < 5) {
                    continue;
                }
                LocalDate date = LocalDate.parse(year + "-" + mmdd);
                boolean rest = entry.getValue().path("holiday").asBoolean(false);
                result.put(date, rest);
            }
        } catch (Exception ex) {
            return result;
        }
        return result;
    }

}
