package cn.iocoder.yudao.module.takeout.service.schedule;

import cn.iocoder.yudao.module.takeout.dal.dataobject.schedule.MerchantScheduleDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.schedule.MerchantScheduleOverrideDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.order.OrderMapper;
import cn.iocoder.yudao.module.takeout.dal.mysql.schedule.MerchantScheduleMapper;
import cn.iocoder.yudao.module.takeout.dal.mysql.schedule.MerchantScheduleOverrideMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.ORDER_MEAL_QUOTA_EXCEEDED;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.ORDER_MEAL_TIME_NOT_ALLOWED;

/**
 * 商家接单时间校验（下单/结算服务端二次校验）
 */
@Service
public class MerchantScheduleValidateService {

    @Resource
    private MerchantScheduleMapper merchantScheduleMapper;

    @Resource
    private MerchantScheduleOverrideMapper merchantScheduleOverrideMapper;

    @Resource
    private OrderMapper orderMapper;

    public void validateOrderMealTime(Long merchantId, Integer mealType, LocalDate expectedDate) {
        if (merchantId == null || mealType == null || expectedDate == null) {
            return;
        }
        MerchantScheduleDO schedule = resolveEffectiveSchedule(merchantId, mealType, expectedDate);
        if (schedule == null) {
            return;
        }

        validateDateAndTimeWindow(schedule, expectedDate);
        validateMaxOrders(schedule, merchantId, mealType, expectedDate);
    }

    /**
     * 剩余可接单量；未配置 maxOrders 时返回 null
     */
    public Integer getRemainingOrderQuota(Long merchantId, Integer mealType, LocalDate expectedDate) {
        if (merchantId == null || mealType == null || expectedDate == null) {
            return null;
        }
        try {
            MerchantScheduleDO schedule = findEffectiveScheduleOrNull(merchantId, mealType, expectedDate);
            if (schedule == null || schedule.getMaxOrders() == null || schedule.getMaxOrders() <= 0) {
                return null;
            }
            long count = countActiveOrders(merchantId, mealType, expectedDate);
            return Math.max(0, schedule.getMaxOrders() - (int) count);
        } catch (Exception ex) {
            return 0;
        }
    }

    public Integer getMaxOrders(Long merchantId, Integer mealType, LocalDate expectedDate) {
        if (merchantId == null || mealType == null || expectedDate == null) {
            return null;
        }
        MerchantScheduleDO schedule = findEffectiveScheduleOrNull(merchantId, mealType, expectedDate);
        return schedule != null ? schedule.getMaxOrders() : null;
    }

    /**
     * 查询有效排班（不抛异常；关闭/不存在返回 null）
     */
    public MerchantScheduleDO findEffectiveScheduleOrNull(Long merchantId, Integer mealType, LocalDate expectedDate) {
        if (merchantId == null || mealType == null || expectedDate == null) {
            return null;
        }
        MerchantScheduleOverrideDO override = merchantScheduleOverrideMapper
                .selectByMerchantIdAndDateAndMealType(merchantId, expectedDate, mealType);
        if (override != null) {
            if (override.getStatus() == null || override.getStatus() != 1) {
                return null;
            }
            return toScheduleDO(override);
        }
        MerchantScheduleDO base = merchantScheduleMapper.selectByMerchantIdAndMealType(merchantId, mealType);
        if (base == null || base.getStatus() == null || base.getStatus() != 1) {
            return null;
        }
        return base;
    }

    private void validateDateAndTimeWindow(MerchantScheduleDO schedule, LocalDate expectedDate) {
        LocalDate today = LocalDate.now();
        if (expectedDate.isBefore(today)) {
            throw exception(ORDER_MEAL_TIME_NOT_ALLOWED);
        }

        int orderBeforeDays = schedule.getOrderBeforeDays() != null ? schedule.getOrderBeforeDays() : 2;
        if (expectedDate.isAfter(today.plusDays(orderBeforeDays))) {
            throw exception(ORDER_MEAL_TIME_NOT_ALLOWED);
        }

        if (expectedDate.equals(today)) {
            LocalTime now = LocalTime.now();
            if (schedule.getStartTime() != null && now.isBefore(schedule.getStartTime())) {
                throw exception(ORDER_MEAL_TIME_NOT_ALLOWED);
            }
            if (schedule.getEndTime() != null && now.isAfter(schedule.getEndTime())) {
                throw exception(ORDER_MEAL_TIME_NOT_ALLOWED);
            }
        }
    }

    private void validateMaxOrders(MerchantScheduleDO schedule, Long merchantId, Integer mealType,
                                 LocalDate expectedDate) {
        Integer maxOrders = schedule.getMaxOrders();
        if (maxOrders == null || maxOrders <= 0) {
            return;
        }
        long count = countActiveOrders(merchantId, mealType, expectedDate);
        if (count >= maxOrders) {
            throw exception(ORDER_MEAL_QUOTA_EXCEEDED);
        }
    }

    private long countActiveOrders(Long merchantId, Integer mealType, LocalDate expectedDate) {
        Long count = orderMapper.selectCountByMerchantMealAndDate(merchantId, mealType, expectedDate);
        return count != null ? count : 0L;
    }

    private MerchantScheduleDO resolveEffectiveSchedule(Long merchantId, Integer mealType, LocalDate expectedDate) {
        MerchantScheduleDO schedule = findEffectiveScheduleOrNull(merchantId, mealType, expectedDate);
        if (schedule == null) {
            MerchantScheduleOverrideDO override = merchantScheduleOverrideMapper
                    .selectByMerchantIdAndDateAndMealType(merchantId, expectedDate, mealType);
            if (override != null) {
                throw exception(ORDER_MEAL_TIME_NOT_ALLOWED);
            }
            MerchantScheduleDO base = merchantScheduleMapper.selectByMerchantIdAndMealType(merchantId, mealType);
            if (base == null) {
                return null;
            }
            throw exception(ORDER_MEAL_TIME_NOT_ALLOWED);
        }
        return schedule;
    }

    private MerchantScheduleDO toScheduleDO(MerchantScheduleOverrideDO override) {
        return MerchantScheduleDO.builder()
                .merchantId(override.getMerchantId())
                .mealType(override.getMealType())
                .orderBeforeDays(override.getOrderBeforeDays())
                .startTime(override.getStartTime())
                .endTime(override.getEndTime())
                .openHours(override.getOpenHours())
                .maxOrders(override.getMaxOrders())
                .status(override.getStatus())
                .build();
    }

}
