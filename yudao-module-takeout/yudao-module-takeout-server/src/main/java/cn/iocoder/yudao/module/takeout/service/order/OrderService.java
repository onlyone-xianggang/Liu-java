package cn.iocoder.yudao.module.takeout.service.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderDeliveryPointStatItemRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderSummaryRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderTrendItemRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.order.vo.AppOrderCreateReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.order.vo.AppOrderSettlementReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.order.vo.AppOrderSettlementRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderItemDO;

import java.util.List;
import java.util.Map;

/**
 * 外卖订单 Service 接口
 *
 * @author 芋道源码
 */
public interface OrderService {

    /**
     * 获得订单
     *
     * @param id 编号
     * @return 订单
     */
    OrderDO getOrder(Long id);

    /**
     * 根据订单号获得订单
     *
     * @param orderNo 订单号
     * @return 订单
     */
    OrderDO getOrderByOrderNo(String orderNo);

    /**
     * 获得订单分页
     *
     * @param pageReqVO 分页查询
     * @return 订单分页
     */
    PageResult<OrderDO> getOrderPage(OrderPageReqVO pageReqVO);

    /**
     * 获得订单列表，用于导出
     *
     * @param exportReqVO 查询条件
     * @return 订单列表
     */
    List<OrderDO> getOrderList(OrderPageReqVO exportReqVO);

    /**
     * 获得用户的订单列表
     *
     * @param userId 用户ID
     * @return 订单列表
     */
    List<OrderDO> getOrderListByUserId(Long userId);

    /**
     * 获得商家的订单列表
     *
     * @param merchantId 商家ID
     * @return 订单列表
     */
    List<OrderDO> getOrderListByMerchantId(Long merchantId);

    /**
     * 更新订单状态
     *
     * @param id 订单ID
     * @param status 新状态
     */
    void updateOrderStatus(Long id, Integer status);

    /**
     * 商家接单
     *
     * @param id 订单ID
     */
    void acceptOrder(Long id);

    /**
     * 开始制作
     *
     * @param id 订单ID
     */
    void startPreparing(Long id);

    /**
     * 制作完成
     *
     * @param id 订单ID
     */
    void finishPreparing(Long id);

    /**
     * 确认送达
     *
     * @param id 订单ID
     */
    void confirmDelivered(Long id);

    /**
     * 确认完成
     *
     * @param id 订单ID
     */
    void confirmCompleted(Long id);

    /**
     * 取消订单
     *
     * @param id 订单ID
     * @param cancelReason 取消原因
     */
    void cancelOrder(Long id, String cancelReason);

    /**
     * 删除订单
     *
     * @param id 订单ID
     */
    void deleteOrder(Long id);

    /**
     * 校验订单是否存在
     *
     * @param id 订单编号
     */
    void validateOrderExists(Long id);

    /**
     * 获得指定状态的订单列表
     *
     * @param status 订单状态
     * @return 订单列表
     */
    List<OrderDO> getOrderListByStatus(Integer status);

    /**
     * 创建 App 订单（含订单明细）
     *
     * @param userId 用户 ID
     * @param createReqVO 创建参数
     * @return 订单 ID
     */
    Long createAppOrder(Long userId, AppOrderCreateReqVO createReqVO);

    /**
     * 获得订单明细列表
     */
    List<OrderItemDO> getOrderItemList(Long orderId);

    /**
     * 统计用户各状态订单数量
     */
    Map<String, Long> getOrderCountMapByUserId(Long userId);

    /**
     * 更新订单为已支付（支付回调）
     */
    void updateOrderPaid(Long id, Long payOrderId);

    /**
     * 订单结算预览
     */
    AppOrderSettlementRespVO settlementAppOrder(Long userId, AppOrderSettlementReqVO settlementReqVO);

    /**
     * 待支付订单重新发起支付，返回支付单 ID
     */
    Long repayOrder(Long userId, Long orderId);

    /**
     * 同步支付状态：支付单已成功但订单仍为待支付时补偿更新
     */
    void syncOrderPayStatus(Long userId, Long orderId);

    /**
     * 系统自动取消超时未支付订单
     *
     * @return 取消数量
     */
    int cancelOrderBySystem();

    /**
     * 系统自动取消单个超时未支付订单
     */
    void cancelOrderBySystemOne(OrderDO order);

    /**
     * 已送达订单自动确认取餐：超过取餐截止时刻，或送达后超过配置时长（默认 3 小时）
     */
    int autoConfirmDeliveredOrders();

    /**
     * 系统自动标记超时未取订单（兼容旧 Job，内部走自动确认取餐）
     */
    int timeoutUnpickedOrdersBySystem();

    /**
     * 标记单个订单为超时未取
     */
    void timeoutUnpickedOrderOne(OrderDO order);

    /**
     * 发送取餐截止前提醒（站内信）
     */
    int sendPickupRemindersBySystem();

    /**
     * 根据取餐码获得订单
     */
    OrderDO getOrderByPickupCode(String pickupCode);

    /**
     * 管理端按取餐码核销（待取餐 → 已完成）
     */
    void pickUpOrderByPickupCode(String pickupCode);

    /**
     * 店主按商家 + 取餐码查询订单
     */
    OrderDO getOrderByMerchantPickupCode(Long merchantId, String pickupCode);

    /**
     * 店主按商家 + 取餐码核销
     */
    void pickUpOrderByMerchantPickupCode(Long merchantId, String pickupCode);

    /**
     * 管理端订单统计（与分页查询共用筛选条件）
     */
    OrderSummaryRespVO getOrderSummary(OrderPageReqVO reqVO);

    /**
     * 近 N 日订单趋势（按取餐日期）
     */
    List<OrderTrendItemRespVO> getOrderTrend(Long merchantId, Integer days);

    /**
     * 近 N 日按取餐点维度统计（按取餐日期）
     */
    List<OrderDeliveryPointStatItemRespVO> getOrderDeliveryPointStat(Long merchantId, Integer days);

}
