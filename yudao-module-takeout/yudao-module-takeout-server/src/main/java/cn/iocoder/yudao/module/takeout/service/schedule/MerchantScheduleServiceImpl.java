package cn.iocoder.yudao.module.takeout.service.schedule;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.schedule.vo.MerchantSchedulePageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.schedule.vo.MerchantScheduleSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.schedule.MerchantScheduleDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.schedule.MerchantScheduleMapper;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.*;

/**
 * 商家接单时间规则 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class MerchantScheduleServiceImpl implements MerchantScheduleService {

    @Resource
    private MerchantScheduleMapper merchantScheduleMapper;

    @Resource
    private MerchantService merchantService;

    @Override
    public Long createMerchantSchedule(@Valid MerchantScheduleSaveReqVO createReqVO) {
        // 校验商家是否存在
        merchantService.validateMerchantExists(createReqVO.getMerchantId());
        // 校验商家和餐段的组合是否已存在
        validateMerchantMealTypeUnique(createReqVO.getMerchantId(), createReqVO.getMealType(), null);

        // 插入
        MerchantScheduleDO merchantSchedule = MerchantScheduleDO.builder()
                .merchantId(createReqVO.getMerchantId())
                .mealType(createReqVO.getMealType())
                .orderBeforeDays(createReqVO.getOrderBeforeDays())
                .startTime(createReqVO.getStartTime())
                .endTime(createReqVO.getEndTime())
                .openHours(createReqVO.getOpenHours())
                .maxOrders(createReqVO.getMaxOrders())
                .status(createReqVO.getStatus())
                .build();
        merchantScheduleMapper.insert(merchantSchedule);
        // 返回
        return merchantSchedule.getId();
    }

    @Override
    public void updateMerchantSchedule(@Valid MerchantScheduleSaveReqVO updateReqVO) {
        // 校验存在
        validateMerchantScheduleExists(updateReqVO.getId());
        // 校验商家是否存在
        merchantService.validateMerchantExists(updateReqVO.getMerchantId());
        // 校验商家和餐段的组合是否已存在
        validateMerchantMealTypeUnique(updateReqVO.getMerchantId(), updateReqVO.getMealType(), updateReqVO.getId());

        // 更新
        MerchantScheduleDO updateObj = MerchantScheduleDO.builder()
                .id(updateReqVO.getId())
                .merchantId(updateReqVO.getMerchantId())
                .mealType(updateReqVO.getMealType())
                .orderBeforeDays(updateReqVO.getOrderBeforeDays())
                .startTime(updateReqVO.getStartTime())
                .endTime(updateReqVO.getEndTime())
                .openHours(updateReqVO.getOpenHours())
                .maxOrders(updateReqVO.getMaxOrders())
                .status(updateReqVO.getStatus())
                .build();
        merchantScheduleMapper.updateById(updateObj);
    }

    @Override
    public void deleteMerchantSchedule(Long id) {
        // 校验存在
        validateMerchantScheduleExists(id);
        // 删除
        merchantScheduleMapper.deleteById(id);
    }

    @Override
    public MerchantScheduleDO getMerchantSchedule(Long id) {
        return merchantScheduleMapper.selectById(id);
    }

    @Override
    public PageResult<MerchantScheduleDO> getMerchantSchedulePage(MerchantSchedulePageReqVO pageReqVO) {
        return merchantScheduleMapper.selectPage(pageReqVO);
    }

    @Override
    public List<MerchantScheduleDO> getMerchantScheduleListByMerchantId(Long merchantId) {
        return merchantScheduleMapper.selectListByMerchantId(merchantId);
    }

    @Override
    public void validateMerchantScheduleExists(Long id) {
        if (merchantScheduleMapper.selectById(id) == null) {
            throw exception(MERCHANT_SCHEDULE_NOT_EXISTS);
        }
    }

    @Override
    public void validateMerchantMealTypeUnique(Long merchantId, Integer mealType, Long excludeId) {
        MerchantScheduleDO existingSchedule = merchantScheduleMapper.selectByMerchantIdAndMealType(merchantId, mealType);
        if (existingSchedule != null && !existingSchedule.getId().equals(excludeId)) {
            throw exception(MERCHANT_SCHEDULE_MEAL_TYPE_DUPLICATE);
        }
    }

}