package cn.iocoder.yudao.module.takeout.dal.mysql.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 外卖订单 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface OrderMapper extends BaseMapperX<OrderDO> {

    default PageResult<OrderDO> selectPage(OrderPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<OrderDO>()
                .likeIfPresent(OrderDO::getOrderNo, reqVO.getOrderNo())
                .eqIfPresent(OrderDO::getMerchantId, reqVO.getMerchantId())
                .eqIfPresent(OrderDO::getUserId, reqVO.getUserId())
                .eqIfPresent(OrderDO::getStatus, reqVO.getStatus())
                .eqIfPresent(OrderDO::getMealType, reqVO.getMealType())
                .geIfPresent(OrderDO::getExpectedDate, reqVO.getExpectedDateStart())
                .leIfPresent(OrderDO::getExpectedDate, reqVO.getExpectedDateEnd())
                .betweenIfPresent(OrderDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(OrderDO::getId));
    }

    default List<OrderDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<OrderDO>()
                .eq(OrderDO::getUserId, userId)
                .orderByDesc(OrderDO::getId));
    }

    default List<OrderDO> selectListByMerchantId(Long merchantId) {
        return selectList(new LambdaQueryWrapperX<OrderDO>()
                .eq(OrderDO::getMerchantId, merchantId)
                .orderByDesc(OrderDO::getId));
    }

    default OrderDO selectByOrderNo(String orderNo) {
        return selectOne(OrderDO::getOrderNo, orderNo);
    }

    default List<OrderDO> selectListByStatus(Integer status) {
        return selectList(new LambdaQueryWrapperX<OrderDO>()
                .eq(OrderDO::getStatus, status)
                .orderByAsc(OrderDO::getCreateTime));
    }

    default Long selectCountByMerchantId(Long merchantId) {
        return selectCount(OrderDO::getMerchantId, merchantId);
    }

}