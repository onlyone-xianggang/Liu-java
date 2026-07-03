package cn.iocoder.yudao.module.takeout.dal.mysql.apply;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.dal.dataobject.apply.DeliveryLocationApplyDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DeliveryLocationApplyMapper extends BaseMapperX<DeliveryLocationApplyDO> {

    default List<DeliveryLocationApplyDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<DeliveryLocationApplyDO>()
                .eq(DeliveryLocationApplyDO::getUserId, userId)
                .orderByDesc(DeliveryLocationApplyDO::getId));
    }

    default List<DeliveryLocationApplyDO> selectListByMerchantId(Long merchantId, Integer status) {
        return selectList(new LambdaQueryWrapperX<DeliveryLocationApplyDO>()
                .eq(DeliveryLocationApplyDO::getMerchantId, merchantId)
                .eqIfPresent(DeliveryLocationApplyDO::getStatus, status)
                .orderByDesc(DeliveryLocationApplyDO::getId));
    }

}
