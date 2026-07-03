package cn.iocoder.yudao.module.takeout.util;

import cn.hutool.core.util.StrUtil;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * 取餐点营业时段解析（格式：11:40~12:30,17:50~18:20）
 */
public final class DeliveryPointOpenHoursUtils {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("H:mm");

    private DeliveryPointOpenHoursUtils() {
    }

    public static boolean isOpenNow(String openHours) {
        if (StrUtil.isBlank(openHours)) {
            return true;
        }
        LocalTime now = LocalTime.now();
        for (String segment : openHours.split(",")) {
            TimeRange range = parseSegment(segment);
            if (range != null && !now.isBefore(range.start()) && !now.isAfter(range.end())) {
                return true;
            }
        }
        return false;
    }

    private static TimeRange parseSegment(String segment) {
        if (StrUtil.isBlank(segment)) {
            return null;
        }
        String normalized = segment.trim().replace('～', '~').replace('-', '~');
        String[] parts = normalized.split("~");
        if (parts.length != 2) {
            return null;
        }
        try {
            LocalTime start = LocalTime.parse(parts[0].trim(), TIME_FORMATTER);
            LocalTime end = LocalTime.parse(parts[1].trim(), TIME_FORMATTER);
            return new TimeRange(start, end);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private record TimeRange(LocalTime start, LocalTime end) {
    }

}
