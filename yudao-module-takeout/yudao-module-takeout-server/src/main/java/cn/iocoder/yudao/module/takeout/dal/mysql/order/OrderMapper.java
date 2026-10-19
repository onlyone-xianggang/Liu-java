package cn.iocoder.yudao.module.takeout.dal.mysql.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 外卖订单 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface OrderMapper extends BaseMapperX<OrderDO> {

    default PageResult<OrderDO> selectPage(OrderPageReqVO reqVO) {
        return selectPage(reqVO, buildQueryWrapper(reqVO).orderByDesc(OrderDO::getId));
    }

    default LambdaQueryWrapperX<OrderDO> buildQueryWrapper(OrderPageReqVO reqVO) {
        return new LambdaQueryWrapperX<OrderDO>()
                .likeIfPresent(OrderDO::getOrderNo, reqVO.getOrderNo())
                .eqIfPresent(OrderDO::getPickupCode, reqVO.getPickupCode())
                .eqIfPresent(OrderDO::getMerchantId, reqVO.getMerchantId())
                .eqIfPresent(OrderDO::getUserId, reqVO.getUserId())
                .eqIfPresent(OrderDO::getStatus, reqVO.getStatus())
                .eqIfPresent(OrderDO::getMealType, reqVO.getMealType())
                .geIfPresent(OrderDO::getExpectedDate, reqVO.getExpectedDateStart())
                .leIfPresent(OrderDO::getExpectedDate, reqVO.getExpectedDateEnd())
                .betweenIfPresent(OrderDO::getCreateTime, reqVO.getCreateTime());
    }

    default Long selectCountByQuery(OrderPageReqVO reqVO) {
        return selectCount(buildQueryWrapper(reqVO));
    }

    default Long selectCountByQueryAndStatus(OrderPageReqVO reqVO, Integer status) {
        return selectCount(buildQueryWrapper(reqVO).eq(OrderDO::getStatus, status));
    }

    default Long selectPayAmountByQuery(OrderPageReqVO reqVO) {
        List<OrderDO> list = selectList(buildQueryWrapper(reqVO)
                .in(OrderDO::getStatus, List.of(1, 2, 3, 4))
                .select(OrderDO::getTotalAmount));
        return list.stream()
                .mapToLong(order -> order.getTotalAmount() != null ? order.getTotalAmount() : 0L)
                .sum();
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

    default OrderDO selectByPickupCode(String pickupCode) {
        return selectOne(OrderDO::getPickupCode, pickupCode);
    }

    default List<OrderDO> selectListByStatus(Integer status) {
        return selectList(new LambdaQueryWrapperX<OrderDO>()
                .eq(OrderDO::getStatus, status)
                .orderByAsc(OrderDO::getCreateTime));
    }

    default Long selectCountByMerchantId(Long merchantId) {
        return selectCount(OrderDO::getMerchantId, merchantId);
    }

    /**
     * 统计某自然日已支付/履约订单数（不含待支付、已取消），用于抽奖现金券配额。
     */
    default Long selectCountPaidOnDate(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        return selectCount(new LambdaQueryWrapperX<OrderDO>()
                .ge(OrderDO::getCreateTime, start)
                .lt(OrderDO::getCreateTime, end)
                .notIn(OrderDO::getStatus, List.of(0, 5)));
    }

    default Long selectCountByUserIdAndStatus(Long userId, Integer status) {
        return selectCount(new LambdaQueryWrapperX<OrderDO>()
                .eq(OrderDO::getUserId, userId)
                .eqIfPresent(OrderDO::getStatus, status));
    }

    /**
     * 统计商家某餐段、某日期的有效订单数（不含已取消）
     */
    default Long selectCountByMerchantMealAndDate(Long merchantId, Integer mealType, LocalDate expectedDate) {
        return selectCount(new LambdaQueryWrapperX<OrderDO>()
                .eq(OrderDO::getMerchantId, merchantId)
                .eq(OrderDO::getMealType, mealType)
                .eq(OrderDO::getExpectedDate, expectedDate)
                .notIn(OrderDO::getStatus, List.of(5)));
    }

    /**
     * 查询待支付且已过期的订单（优先 auto_cancel_time，兼容历史无该字段的订单）
     */
    default List<OrderDO> selectListPendingPaymentExpired(LocalDateTime createExpireBefore) {
        LocalDateTime now = LocalDateTime.now();
        return selectList(new LambdaQueryWrapperX<OrderDO>()
                .eq(OrderDO::getStatus, 0)
                .and(w -> w.lt(OrderDO::getAutoCancelTime, now)
                        .or(sub -> sub.isNull(OrderDO::getAutoCancelTime)
                                .lt(OrderDO::getCreateTime, createExpireBefore)))
                .orderByAsc(OrderDO::getCreateTime));
    }

    /**
     * 查询待取餐且取餐日不晚于指定日期的订单
     */
    default List<OrderDO> selectListByStatusAndExpectedDateLte(Integer status, LocalDate date) {
        return selectList(new LambdaQueryWrapperX<OrderDO>()
                .eq(OrderDO::getStatus, status)
                .le(OrderDO::getExpectedDate, date)
                .orderByAsc(OrderDO::getExpectedDate)
                .orderByAsc(OrderDO::getId));
    }

    default List<OrderDO> selectListByStatusAndDeliveredTimeBefore(Integer status, LocalDateTime before) {
        return selectList(new LambdaQueryWrapperX<OrderDO>()
                .eq(OrderDO::getStatus, status)
                .lt(OrderDO::getDeliveredTime, before)
                .orderByAsc(OrderDO::getDeliveredTime));
    }

    default List<OrderDO> selectListByMerchantAndDateAndMeal(Long merchantId, LocalDate expectedDate,
                                                             Integer mealType, List<Integer> statuses) {
        return selectList(new LambdaQueryWrapperX<OrderDO>()
                .eq(OrderDO::getMerchantId, merchantId)
                .eq(OrderDO::getExpectedDate, expectedDate)
                .eqIfPresent(OrderDO::getMealType, mealType)
                .in(OrderDO::getStatus, statuses)
                .orderByAsc(OrderDO::getDeliveryPointId)
                .orderByAsc(OrderDO::getId));
    }

    /**
     * 按取餐日期范围查询订单（统计用，仅返回必要字段）
     */
    default List<OrderDO> selectListByExpectedDateRange(Long merchantId, LocalDate start, LocalDate end) {
        return selectList(new LambdaQueryWrapperX<OrderDO>()
                .eqIfPresent(OrderDO::getMerchantId, merchantId)
                .ge(OrderDO::getExpectedDate, start)
                .le(OrderDO::getExpectedDate, end)
                .select(OrderDO::getExpectedDate, OrderDO::getStatus, OrderDO::getTotalAmount,
                        OrderDO::getDeliveryPointId));
    }

}