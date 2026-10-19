package cn.iocoder.yudao.module.takeout.service.deliveryslot;

import cn.iocoder.yudao.module.takeout.controller.app.config.vo.AppDeliverySlotOptionVO;
import cn.iocoder.yudao.module.takeout.controller.app.config.vo.AppDeliverySlotRespVO;
import cn.iocoder.yudao.module.takeout.framework.order.config.TakeoutOrderProperties;
import cn.iocoder.yudao.module.takeout.service.holiday.HolidayService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.ORDER_CLOSED_HOLIDAY;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.ORDER_MEAL_SLOT_INVALID;

@Service
public class DeliverySlotService {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    @Resource
    private HolidayService holidayService;

    @Resource
    private TakeoutOrderProperties takeoutOrderProperties;

    public AppDeliverySlotRespVO getCurrentOptions() {
        LocalTime lunchCut = lunchCutoff();
        LocalTime dinnerCut = dinnerCutoff();
        AppDeliverySlotRespVO resp = new AppDeliverySlotRespVO();
        resp.setLunchCutoffTime(lunchCut.format(TIME_FMT));
        resp.setDinnerCutoffTime(dinnerCut.format(TIME_FMT));
        LocalDateTime now = LocalDateTime.now();
        if (holidayService.isClosedDay(now.toLocalDate())) {
            resp.setOrderable(false);
            resp.setClosedReason("周日及法定节假日不可点餐");
            resp.setOptions(List.of());
            return resp;
        }
        List<DeliverySlot> slots = DeliverySlotCalculator.nextTwo(now, lunchCut, dinnerCut,
                date -> !holidayService.isClosedDay(date));
        List<AppDeliverySlotOptionVO> options = new ArrayList<>();
        LocalDate today = now.toLocalDate();
        for (int i = 0; i < slots.size(); i++) {
            DeliverySlot slot = slots.get(i);
            AppDeliverySlotOptionVO vo = new AppDeliverySlotOptionVO();
            vo.setTimeSlot(slot.timeSlot());
            vo.setTimeSlotName(slot.timeSlot() == 2 ? "晚餐" : "午餐");
            vo.setExpectedDate(slot.expectedDate());
            vo.setDayLabel(dayLabel(today, slot.expectedDate()));
            vo.setLabel(vo.getDayLabel() + "的" + vo.getTimeSlotName()
                    + "（" + slot.expectedDate().format(DATE_FMT) + "）");
            vo.setDefaultSelected(i == 0);
            options.add(vo);
        }
        resp.setOrderable(!options.isEmpty());
        resp.setClosedReason(options.isEmpty() ? "当前无可配送餐段" : null);
        resp.setOptions(options);
        return resp;
    }

    public void validateSelected(Integer mealType, LocalDate expectedDate) {
        if (holidayService.isClosedDay(LocalDate.now())) {
            throw exception(ORDER_CLOSED_HOLIDAY);
        }
        if (mealType == null || expectedDate == null) {
            throw exception(ORDER_MEAL_SLOT_INVALID);
        }
        if (holidayService.isClosedDay(expectedDate)) {
            throw exception(ORDER_CLOSED_HOLIDAY);
        }
        List<DeliverySlot> slots = DeliverySlotCalculator.nextTwo(LocalDateTime.now(), lunchCutoff(), dinnerCutoff(),
                date -> !holidayService.isClosedDay(date));
        boolean match = slots.stream().anyMatch(slot ->
                slot.timeSlot() == mealType && slot.expectedDate().equals(expectedDate));
        if (!match) {
            throw exception(ORDER_MEAL_SLOT_INVALID);
        }
    }

    private LocalTime lunchCutoff() {
        return parseTime(takeoutOrderProperties.getLunchOrderCutoffTime(), LocalTime.of(9, 40));
    }

    private LocalTime dinnerCutoff() {
        return parseTime(takeoutOrderProperties.getDinnerOrderCutoffTime(), LocalTime.of(16, 40));
    }

    private static LocalTime parseTime(String value, LocalTime fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return LocalTime.parse(value.trim());
    }

    static String dayLabel(LocalDate today, LocalDate date) {
        long days = ChronoUnit.DAYS.between(today, date);
        if (days == 0) {
            return "今天";
        }
        if (days == 1) {
            return "明天";
        }
        if (days == 2) {
            return "后天";
        }
        return date.getMonthValue() + "月" + date.getDayOfMonth() + "日";
    }

}
