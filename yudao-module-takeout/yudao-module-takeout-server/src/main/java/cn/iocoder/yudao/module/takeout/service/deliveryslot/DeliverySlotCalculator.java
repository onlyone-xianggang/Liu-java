package cn.iocoder.yudao.module.takeout.service.deliveryslot;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * 滚动双项：09:40 前=今日午+今日晚；09:40～16:40=今日晚+次日午；16:40 后=次日午+次日晚。
 * 闭店日整日跳过。
 */
public final class DeliverySlotCalculator {

    private DeliverySlotCalculator() {
    }

    public static List<DeliverySlot> nextTwo(LocalDateTime now, LocalTime lunchCutoff, LocalTime dinnerCutoff,
                                           Predicate<LocalDate> orderableDate) {
        LocalDate today = now.toLocalDate();
        if (!orderableDate.test(today)) {
            return List.of();
        }
        LocalTime time = now.toLocalTime();
        LocalDate startDate = today;
        int startMeal;
        if (time.isBefore(lunchCutoff)) {
            startMeal = 1;
        } else if (time.isBefore(dinnerCutoff)) {
            startMeal = 2;
        } else {
            startMeal = 1;
            startDate = today.plusDays(1);
        }
        List<DeliverySlot> options = new ArrayList<>(2);
        LocalDate date = startDate;
        int meal = startMeal;
        int guard = 0;
        while (options.size() < 2 && guard++ < 40) {
            if (!orderableDate.test(date)) {
                meal = 1;
                date = date.plusDays(1);
                continue;
            }
            options.add(new DeliverySlot(date, meal));
            if (meal == 1) {
                meal = 2;
            } else {
                meal = 1;
                date = date.plusDays(1);
            }
        }
        return options;
    }

}
