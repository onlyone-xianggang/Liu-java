package cn.iocoder.yudao.module.takeout.service.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderDO;

import java.util.List;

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

}
