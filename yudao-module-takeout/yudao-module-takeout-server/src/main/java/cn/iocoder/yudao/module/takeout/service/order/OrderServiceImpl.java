package cn.iocoder.yudao.module.takeout.service.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.order.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.*;

/**
 * 外卖订单 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class OrderServiceImpl implements OrderService {

    @Resource
    private OrderMapper orderMapper;

    // 订单状态常量
    private static final Integer STATUS_PENDING_PAYMENT = 0; // 待支付
    private static final Integer STATUS_PAID = 1; // 已支付
    private static final Integer STATUS_PREPARING = 2; // 制作中
    private static final Integer STATUS_READY = 3; // 待取餐
    private static final Integer STATUS_COMPLETED = 4; // 已完成
    private static final Integer STATUS_CANCELED = 5; // 已取消
    private static final Integer STATUS_TIMEOUT = 6; // 超时未取

    @Override
    public void validateOrderExists(Long id) {
        if (orderMapper.selectById(id) == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
    }

    @Override
    public OrderDO getOrder(Long id) {
        return orderMapper.selectById(id);
    }

    @Override
    public OrderDO getOrderByOrderNo(String orderNo) {
        return orderMapper.selectByOrderNo(orderNo);
    }

    @Override
    public PageResult<OrderDO> getOrderPage(OrderPageReqVO pageReqVO) {
        return orderMapper.selectPage(pageReqVO);
    }

    @Override
    public List<OrderDO> getOrderList(OrderPageReqVO exportReqVO) {
        return orderMapper.selectPage(exportReqVO).getList();
    }

    @Override
    public List<OrderDO> getOrderListByUserId(Long userId) {
        return orderMapper.selectListByUserId(userId);
    }

    @Override
    public List<OrderDO> getOrderListByMerchantId(Long merchantId) {
        return orderMapper.selectListByMerchantId(merchantId);
    }

    @Override
    public List<OrderDO> getOrderListByStatus(Integer status) {
        return orderMapper.selectListByStatus(status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrderStatus(Long id, Integer status) {
        OrderDO order = getOrder(id);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }

        // 更新订单状态
        OrderDO updateObj = new OrderDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        orderMapper.updateById(updateObj);

        log.info("订单状态更新：订单ID={}, 旧状态={}, 新状态={}", order.getId(), order.getStatus(), status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void acceptOrder(Long id) {
        OrderDO order = getOrder(id);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        if (!STATUS_PAID.equals(order.getStatus())) {
            throw exception(ORDER_STATUS_INVALID);
        }

        // 更新为制作中
        OrderDO updateObj = new OrderDO();
        updateObj.setId(id);
        updateObj.setStatus(STATUS_PREPARING);
        updateObj.setAcceptedTime(LocalDateTime.now());
        orderMapper.updateById(updateObj);

        log.info("商家接单：订单ID={}, 订单号={}", order.getId(), order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startPreparing(Long id) {
        OrderDO order = getOrder(id);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        if (!STATUS_PREPARING.equals(order.getStatus())) {
            throw exception(ORDER_STATUS_INVALID);
        }

        // 更新制作开始时间
        OrderDO updateObj = new OrderDO();
        updateObj.setId(id);
        updateObj.setPreparingTime(LocalDateTime.now());
        orderMapper.updateById(updateObj);

        log.info("开始制作：订单ID={}, 订单号={}", order.getId(), order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finishPreparing(Long id) {
        OrderDO order = getOrder(id);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        if (!STATUS_PREPARING.equals(order.getStatus())) {
            throw exception(ORDER_STATUS_INVALID);
        }

        // 更新为待取餐
        OrderDO updateObj = new OrderDO();
        updateObj.setId(id);
        updateObj.setStatus(STATUS_READY);
        updateObj.setReadyTime(LocalDateTime.now());
        orderMapper.updateById(updateObj);

        log.info("制作完成：订单ID={}, 订单号={}", order.getId(), order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmDelivered(Long id) {
        OrderDO order = getOrder(id);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        if (!STATUS_READY.equals(order.getStatus())) {
            throw exception(ORDER_STATUS_INVALID);
        }

        // 更新送达时间
        OrderDO updateObj = new OrderDO();
        updateObj.setId(id);
        updateObj.setDeliveredTime(LocalDateTime.now());
        orderMapper.updateById(updateObj);

        log.info("确认送达：订单ID={}, 订单号={}", order.getId(), order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmCompleted(Long id) {
        OrderDO order = getOrder(id);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        if (!STATUS_READY.equals(order.getStatus())) {
            throw exception(ORDER_STATUS_INVALID);
        }

        // 更新为已完成
        OrderDO updateObj = new OrderDO();
        updateObj.setId(id);
        updateObj.setStatus(STATUS_COMPLETED);
        updateObj.setCompletedTime(LocalDateTime.now());
        orderMapper.updateById(updateObj);

        log.info("订单完成：订单ID={}, 订单号={}", order.getId(), order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long id, String cancelReason) {
        OrderDO order = getOrder(id);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        
        // 只有待支付、已支付状态才能取消
        if (!STATUS_PENDING_PAYMENT.equals(order.getStatus()) && 
            !STATUS_PAID.equals(order.getStatus())) {
            throw exception(ORDER_STATUS_INVALID);
        }

        // 更新为已取消
        OrderDO updateObj = new OrderDO();
        updateObj.setId(id);
        updateObj.setStatus(STATUS_CANCELED);
        updateObj.setCanceledTime(LocalDateTime.now());
        updateObj.setCancelReason(cancelReason);
        orderMapper.updateById(updateObj);

        log.info("订单取消：订单ID={}, 订单号={}, 取消原因={}", order.getId(), order.getOrderNo(), cancelReason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(Long id) {
        OrderDO order = getOrder(id);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        
        // 只有已完成、已取消的订单可以删除
        if (!STATUS_COMPLETED.equals(order.getStatus()) && 
            !STATUS_CANCELED.equals(order.getStatus())) {
            throw exception(ORDER_STATUS_INVALID);
        }

        // 删除订单
        orderMapper.deleteById(id);

        log.info("订单删除：订单ID={}, 订单号={}", order.getId(), order.getOrderNo());
    }

}
