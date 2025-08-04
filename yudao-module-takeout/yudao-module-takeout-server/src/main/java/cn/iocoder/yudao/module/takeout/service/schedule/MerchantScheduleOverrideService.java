package cn.iocoder.yudao.module.takeout.service.schedule;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.schedule.vo.MerchantScheduleOverridePageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.schedule.vo.MerchantScheduleOverrideSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.schedule.MerchantScheduleOverrideDO;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;

/**
 * 商家特殊日期时间规则覆盖 Service 接口
 *
 * @author 芋道源码
 */
public interface MerchantScheduleOverrideService {

    /**
     * 创建商家特殊日期时间规则覆盖
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createMerchantScheduleOverride(@Valid MerchantScheduleOverrideSaveReqVO createReqVO);

    /**
     * 更新商家特殊日期时间规则覆盖
     *
     * @param updateReqVO 更新信息
     */
    void updateMerchantScheduleOverride(@Valid MerchantScheduleOverrideSaveReqVO updateReqVO);

    /**
     * 删除商家特殊日期时间规则覆盖
     *
     * @param id 编号
     */
    void deleteMerchantScheduleOverride(Long id);

    /**
     * 获得商家特殊日期时间规则覆盖
     *
     * @param id 编号
     * @return 商家特殊日期时间规则覆盖
     */
    MerchantScheduleOverrideDO getMerchantScheduleOverride(Long id);

    /**
     * 获得商家特殊日期时间规则覆盖分页
     *
     * @param pageReqVO 分页查询
     * @return 商家特殊日期时间规则覆盖分页
     */
    PageResult<MerchantScheduleOverrideDO> getMerchantScheduleOverridePage(MerchantScheduleOverridePageReqVO pageReqVO);

    /**
     * 获得商家在指定日期范围内的特殊规则列表
     *
     * @param merchantId 商家ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 特殊规则列表
     */
    List<MerchantScheduleOverrideDO> getMerchantScheduleOverrideListByDateRange(Long merchantId, LocalDate startDate, LocalDate endDate);

    /**
     * 校验商家特殊日期时间规则覆盖是否存在
     *
     * @param id 编号
     */
    void validateMerchantScheduleOverrideExists(Long id);

    /**
     * 校验商家、日期和餐段的组合是否已存在
     *
     * @param merchantId 商家ID
     * @param ruleDate 特殊日期
     * @param mealType 餐段类型
     * @param excludeId 排除的ID（更新时使用）
     */
    void validateMerchantDateMealTypeUnique(Long merchantId, LocalDate ruleDate, Integer mealType, Long excludeId);

}