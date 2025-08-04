package cn.iocoder.yudao.module.takeout.dal.mysql.deliverypoint;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.admin.deliverypoint.vo.DeliveryPointPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.deliverypoint.DeliveryPointDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 外卖取餐点 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface DeliveryPointMapper extends BaseMapperX<DeliveryPointDO> {

    default PageResult<DeliveryPointDO> selectPage(DeliveryPointPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DeliveryPointDO>()
                .eqIfPresent(DeliveryPointDO::getMerchantId, reqVO.getMerchantId())
                .likeIfPresent(DeliveryPointDO::getPointName, reqVO.getPointName())
                .eqIfPresent(DeliveryPointDO::getStatus, reqVO.getStatus())
                .likeIfPresent(DeliveryPointDO::getCity, reqVO.getCity())
                .likeIfPresent(DeliveryPointDO::getDistrict, reqVO.getDistrict())
                .betweenIfPresent(DeliveryPointDO::getCreateTime, reqVO.getCreateTime())
                .orderByAsc(DeliveryPointDO::getSortOrder)
                .orderByDesc(DeliveryPointDO::getId));
    }

    default List<DeliveryPointDO> selectListByMerchantId(Long merchantId) {
        return selectList(new LambdaQueryWrapperX<DeliveryPointDO>()
                .eq(DeliveryPointDO::getMerchantId, merchantId)
                .eq(DeliveryPointDO::getStatus, 1) // 只查询启用的
                .orderByAsc(DeliveryPointDO::getSortOrder));
    }

    default DeliveryPointDO selectByMerchantIdAndName(Long merchantId, String pointName) {
        return selectOne(new LambdaQueryWrapperX<DeliveryPointDO>()
                .eq(DeliveryPointDO::getMerchantId, merchantId)
                .eq(DeliveryPointDO::getPointName, pointName));
    }

}