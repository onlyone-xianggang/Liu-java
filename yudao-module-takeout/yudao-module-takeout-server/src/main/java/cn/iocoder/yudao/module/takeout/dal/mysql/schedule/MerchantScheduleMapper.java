package cn.iocoder.yudao.module.takeout.dal.mysql.schedule;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.admin.schedule.vo.MerchantSchedulePageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.schedule.MerchantScheduleDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 商家接单时间规则 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface MerchantScheduleMapper extends BaseMapperX<MerchantScheduleDO> {

    default PageResult<MerchantScheduleDO> selectPage(MerchantSchedulePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MerchantScheduleDO>()
                .eqIfPresent(MerchantScheduleDO::getMerchantId, reqVO.getMerchantId())
                .eqIfPresent(MerchantScheduleDO::getMealType, reqVO.getMealType())
                .eqIfPresent(MerchantScheduleDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(MerchantScheduleDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(MerchantScheduleDO::getId));
    }

    default List<MerchantScheduleDO> selectListByMerchantId(Long merchantId) {
        return selectList(new LambdaQueryWrapperX<MerchantScheduleDO>()
                .eq(MerchantScheduleDO::getMerchantId, merchantId)
                .eq(MerchantScheduleDO::getStatus, 1)
                .orderByAsc(MerchantScheduleDO::getMealType));
    }

    default MerchantScheduleDO selectByMerchantIdAndMealType(Long merchantId, Integer mealType) {
        return selectOne(new LambdaQueryWrapperX<MerchantScheduleDO>()
                .eq(MerchantScheduleDO::getMerchantId, merchantId)
                .eq(MerchantScheduleDO::getMealType, mealType));
    }

}