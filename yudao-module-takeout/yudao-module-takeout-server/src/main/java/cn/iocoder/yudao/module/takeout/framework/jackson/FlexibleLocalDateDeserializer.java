package cn.iocoder.yudao.module.takeout.framework.jackson;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 兼容前端展示文案：{@code 2026-10-22} / {@code 2026-10-22 晚餐} / {@code 2026-10-22 午餐}。
 * 只取其中的 {@code yyyy-MM-dd}；餐次仍走独立字段 {@code mealType}/{@code timeSlot}。
 */
public class FlexibleLocalDateDeserializer extends JsonDeserializer<LocalDate> {

    private static final Pattern DATE = Pattern.compile("(\\d{4}-\\d{2}-\\d{2})");

    @Override
    public LocalDate deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonToken token = p.currentToken();
        if (token == JsonToken.VALUE_NULL) {
            return null;
        }
        if (token == JsonToken.VALUE_NUMBER_INT) {
            // 极少见：按 epoch day 不支持，仍按字符串失败提示
            return LocalDate.ofEpochDay(p.getLongValue());
        }
        String text = p.getValueAsString();
        if (text == null || text.isBlank()) {
            return null;
        }
        Matcher matcher = DATE.matcher(text.trim());
        if (matcher.find()) {
            return LocalDate.parse(matcher.group(1));
        }
        return (LocalDate) ctxt.handleWeirdStringValue(LocalDate.class, text,
                "期望 yyyy-MM-dd，可带餐次后缀如「2026-10-22 晚餐」");
    }
}
