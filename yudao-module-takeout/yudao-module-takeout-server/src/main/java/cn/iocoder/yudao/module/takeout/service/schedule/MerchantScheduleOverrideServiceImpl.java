package cn.iocoder.yudao.module.takeout.service.schedule;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.schedule.vo.MerchantScheduleOverridePageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.schedule.vo.MerchantScheduleOverrideSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.schedule.MerchantScheduleOverrideDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.schedule.MerchantScheduleOverrideMapper;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.*;

/**
 * 商家特殊日期时间规则覆盖 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class MerchantScheduleOverrideServiceImpl implements MerchantScheduleOverrideService {

    @Resource
    private MerchantScheduleOverrideMapper merchantScheduleOverrideMapper;

    @Resource
    private MerchantService merchantService;

    @Override
    public Long createMerchantScheduleOverride(@Valid MerchantScheduleOverrideSaveReqVO createReqVO) {
        // 校验商家是否存在
        merchantService.validateMerchantExists(createReqVO.getMerchantId());
        // 校验商家、日期和餐段的组合是否已存在
        validateMerchantDateMealTypeUnique(createReqVO.getMerchantId(), createReqVO.getRuleDate(), 
                createReqVO.getMealType(), null);

        // 插入
        MerchantScheduleOverrideDO scheduleOverride = MerchantScheduleOverrideDO.builder()
                .merchantId(createReqVO.getMerchantId())
                .ruleDate(createReqVO.getRuleDate())
                .mealType(createReqVO.getMealType())
                .orderBeforeDays(createReqVO.getOrderBeforeDays())
                .startTime(createReqVO.getStartTime())
                .endTime(createReqVO.getEndTime())
                .openHours(createReqVO.getOpenHours())
                .maxOrders(createReqVO.getMaxOrders())
                .status(createReqVO.getStatus())
                .build();
        merchantScheduleOverrideMapper.insert(scheduleOverride);
        // 返回
        return scheduleOverride.getId();
    }

    @Override
    public void updateMerchantScheduleOverride(@Valid MerchantScheduleOverrideSaveReqVO updateReqVO) {
        // 校验存在
        validateMerchantScheduleOverrideExists(updateReqVO.getId());
        // 校验商家是否存在
        merchantService.validateMerchantExists(updateReqVO.getMerchantId());
        // 校验商家、日期和餐段的组合是否已存在
        validateMerchantDateMealTypeUnique(updateReqVO.getMerchantId(), updateReqVO.getRuleDate(), 
                updateReqVO.getMealType(), updateReqVO.getId());

        // 更新
        MerchantScheduleOverrideDO updateObj = MerchantScheduleOverrideDO.builder()
                .id(updateReqVO.getId())
                .merchantId(updateReqVO.getMerchantId())
                .ruleDate(updateReqVO.getRuleDate())
                .mealType(updateReqVO.getMealType())
                .orderBeforeDays(updateReqVO.getOrderBeforeDays())
                .startTime(updateReqVO.getStartTime())
                .endTime(updateReqVO.getEndTime())
                .openHours(updateReqVO.getOpenHours())
                .maxOrders(updateReqVO.getMaxOrders())
                .status(updateReqVO.getStatus())
                .build();
        merchantScheduleOverrideMapper.updateById(updateObj);
    }

    @Override
    public void deleteMerchantScheduleOverride(Long id) {
        // 校验存在
        validateMerchantScheduleOverrideExists(id);
        // 删除
        merchantScheduleOverrideMapper.deleteById(id);
    }

    @Override
    public MerchantScheduleOverrideDO getMerchantScheduleOverride(Long id) {
        return merchantScheduleOverrideMapper.selectById(id);
    }

    @Override
    public PageResult<MerchantScheduleOverrideDO> getMerchantScheduleOverridePage(MerchantScheduleOverridePageReqVO pageReqVO) {
        return merchantScheduleOverrideMapper.selectPage(pageReqVO);
    }

    @Override
    public List<MerchantScheduleOverrideDO> getMerchantScheduleOverrideListByDateRange(Long merchantId, LocalDate startDate, LocalDate endDate) {
        return merchantScheduleOverrideMapper.selectListByMerchantIdAndDateRange(merchantId, startDate, endDate);
    }

    @Override
    public void validateMerchantScheduleOverrideExists(Long id) {
        if (merchantScheduleOverrideMapper.selectById(id) == null) {
            throw exception(MERCHANT_SCHEDULE_OVERRIDE_NOT_EXISTS);
        }
    }

    @Override
    public void validateMerchantDateMealTypeUnique(Long merchantId, LocalDate ruleDate, Integer mealType, Long excludeId) {
        MerchantScheduleOverrideDO existingOverride = merchantScheduleOverrideMapper.selectByMerchantIdAndDateAndMealType(
                merchantId, ruleDate, mealType);
        if (existingOverride != null && !existingOverride.getId().equals(excludeId)) {
            throw exception(MERCHANT_SCHEDULE_OVERRIDE_DUPLICATE);
        }
    }

}