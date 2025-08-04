package cn.iocoder.yudao.module.takeout.dal.mysql.schedule;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.admin.schedule.vo.MerchantScheduleOverridePageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.schedule.MerchantScheduleOverrideDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

/**
 * 商家特殊日期时间规则覆盖 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface MerchantScheduleOverrideMapper extends BaseMapperX<MerchantScheduleOverrideDO> {

    default PageResult<MerchantScheduleOverrideDO> selectPage(MerchantScheduleOverridePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MerchantScheduleOverrideDO>()
                .eqIfPresent(MerchantScheduleOverrideDO::getMerchantId, reqVO.getMerchantId())
                .eqIfPresent(MerchantScheduleOverrideDO::getRuleDate, reqVO.getRuleDate())
                .eqIfPresent(MerchantScheduleOverrideDO::getMealType, reqVO.getMealType())
                .eqIfPresent(MerchantScheduleOverrideDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(MerchantScheduleOverrideDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(MerchantScheduleOverrideDO::getRuleDate)
                .orderByAsc(MerchantScheduleOverrideDO::getMealType));
    }

    default List<MerchantScheduleOverrideDO> selectListByMerchantIdAndDateRange(Long merchantId, LocalDate startDate, LocalDate endDate) {
        return selectList(new LambdaQueryWrapperX<MerchantScheduleOverrideDO>()
                .eq(MerchantScheduleOverrideDO::getMerchantId, merchantId)
                .ge(MerchantScheduleOverrideDO::getRuleDate, startDate)
                .le(MerchantScheduleOverrideDO::getRuleDate, endDate)
                .eq(MerchantScheduleOverrideDO::getStatus, 1)
                .orderByAsc(MerchantScheduleOverrideDO::getRuleDate)
                .orderByAsc(MerchantScheduleOverrideDO::getMealType));
    }

    default MerchantScheduleOverrideDO selectByMerchantIdAndDateAndMealType(Long merchantId, LocalDate ruleDate, Integer mealType) {
        return selectOne(new LambdaQueryWrapperX<MerchantScheduleOverrideDO>()
                .eq(MerchantScheduleOverrideDO::getMerchantId, merchantId)
                .eq(MerchantScheduleOverrideDO::getRuleDate, ruleDate)
                .eq(MerchantScheduleOverrideDO::getMealType, mealType));
    }

}