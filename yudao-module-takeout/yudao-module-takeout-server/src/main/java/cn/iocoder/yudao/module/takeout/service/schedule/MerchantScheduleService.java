package cn.iocoder.yudao.module.takeout.service.schedule;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.schedule.vo.MerchantSchedulePageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.schedule.vo.MerchantScheduleSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.schedule.MerchantScheduleDO;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 商家接单时间规则 Service 接口
 *
 * @author 芋道源码
 */
public interface MerchantScheduleService {

    /**
     * 创建商家接单时间规则
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createMerchantSchedule(@Valid MerchantScheduleSaveReqVO createReqVO);

    /**
     * 更新商家接单时间规则
     *
     * @param updateReqVO 更新信息
     */
    void updateMerchantSchedule(@Valid MerchantScheduleSaveReqVO updateReqVO);

    /**
     * 删除商家接单时间规则
     *
     * @param id 编号
     */
    void deleteMerchantSchedule(Long id);

    /**
     * 获得商家接单时间规则
     *
     * @param id 编号
     * @return 商家接单时间规则
     */
    MerchantScheduleDO getMerchantSchedule(Long id);

    /**
     * 获得商家接单时间规则分页
     *
     * @param pageReqVO 分页查询
     * @return 商家接单时间规则分页
     */
    PageResult<MerchantScheduleDO> getMerchantSchedulePage(MerchantSchedulePageReqVO pageReqVO);

    /**
     * 获得商家的接单时间规则列表
     *
     * @param merchantId 商家ID
     * @return 接单时间规则列表
     */
    List<MerchantScheduleDO> getMerchantScheduleListByMerchantId(Long merchantId);

    /**
     * 校验商家接单时间规则是否存在
     *
     * @param id 编号
     */
    void validateMerchantScheduleExists(Long id);

    /**
     * 校验商家和餐段的组合是否已存在
     *
     * @param merchantId 商家ID
     * @param mealType 餐段类型
     * @param excludeId 排除的ID（更新时使用）
     */
    void validateMerchantMealTypeUnique(Long merchantId, Integer mealType, Long excludeId);

}