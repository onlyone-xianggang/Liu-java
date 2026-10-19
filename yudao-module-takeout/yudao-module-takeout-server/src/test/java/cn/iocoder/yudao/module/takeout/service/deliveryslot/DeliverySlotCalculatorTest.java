package cn.iocoder.yudao.module.takeout.service.deliveryslot;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeliverySlotCalculatorTest {

    private static final LocalTime LUNCH = LocalTime.of(9, 40);
    private static final LocalTime DINNER = LocalTime.of(16, 40);

    @Test
    void beforeLunchCutoff_todayLunchAndDinner() {
        LocalDateTime now = LocalDateTime.of(2026, 10, 6, 9, 0);
        List<DeliverySlot> slots = DeliverySlotCalculator.nextTwo(now, LUNCH, DINNER, date -> true);
        assertEquals(List.of(
                new DeliverySlot(LocalDate.of(2026, 10, 6), 1),
                new DeliverySlot(LocalDate.of(2026, 10, 6), 2)
        ), slots);
    }

    @Test
    void afterLunchCutoff_todayDinnerAndTomorrowLunch() {
        LocalDateTime now = LocalDateTime.of(2026, 10, 6, 9, 40);
        List<DeliverySlot> slots = DeliverySlotCalculator.nextTwo(now, LUNCH, DINNER, date -> true);
        assertEquals(List.of(
                new DeliverySlot(LocalDate.of(2026, 10, 6), 2),
                new DeliverySlot(LocalDate.of(2026, 10, 7), 1)
        ), slots);
    }

    @Test
    void afterDinnerCutoff_tomorrowLunchAndDinner() {
        LocalDateTime now = LocalDateTime.of(2026, 10, 6, 16, 40);
        List<DeliverySlot> slots = DeliverySlotCalculator.nextTwo(now, LUNCH, DINNER, date -> true);
        assertEquals(List.of(
                new DeliverySlot(LocalDate.of(2026, 10, 7), 1),
                new DeliverySlot(LocalDate.of(2026, 10, 7), 2)
        ), slots);
    }

    @Test
    void closedToday_empty() {
        LocalDateTime now = LocalDateTime.of(2026, 10, 4, 10, 0);
        List<DeliverySlot> slots = DeliverySlotCalculator.nextTwo(now, LUNCH, DINNER,
                date -> !date.equals(LocalDate.of(2026, 10, 4)));
        assertTrue(slots.isEmpty());
    }

    @Test
    void skipSundayAfterDinnerCutoff() {
        // Saturday 16:40, Sunday closed → Monday lunch+dinner
        LocalDateTime now = LocalDateTime.of(2026, 10, 10, 17, 0);
        Set<LocalDate> closed = Set.of(LocalDate.of(2026, 10, 11));
        List<DeliverySlot> slots = DeliverySlotCalculator.nextTwo(now, LUNCH, DINNER,
                date -> !closed.contains(date));
        assertEquals(List.of(
                new DeliverySlot(LocalDate.of(2026, 10, 12), 1),
                new DeliverySlot(LocalDate.of(2026, 10, 12), 2)
        ), slots);
    }

    @Test
    void skipHolidayBetweenDinnerAndNextLunch() {
        LocalDateTime now = LocalDateTime.of(2026, 10, 6, 10, 0);
        Set<LocalDate> closed = Set.of(LocalDate.of(2026, 10, 7));
        List<DeliverySlot> slots = DeliverySlotCalculator.nextTwo(now, LUNCH, DINNER,
                date -> !closed.contains(date));
        assertEquals(List.of(
                new DeliverySlot(LocalDate.of(2026, 10, 6), 2),
                new DeliverySlot(LocalDate.of(2026, 10, 8), 1)
        ), slots);
    }

}
