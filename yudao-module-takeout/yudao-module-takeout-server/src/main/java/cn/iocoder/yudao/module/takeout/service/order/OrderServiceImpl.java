package cn.iocoder.yudao.module.takeout.service.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderDeliveryPointStatItemRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderSummaryRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderTrendItemRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.order.vo.AppOrderCreateReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.order.vo.AppOrderSettlementReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderItemDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderItemDTO;
import cn.iocoder.yudao.module.takeout.dal.mysql.order.OrderItemMapper;
import cn.iocoder.yudao.module.takeout.dal.mysql.order.OrderMapper;
import cn.iocoder.yudao.module.takeout.service.dish.DishService;
import cn.iocoder.yudao.module.takeout.controller.app.order.vo.AppOrderSettlementRespVO;
import cn.iocoder.yudao.module.takeout.service.points.TakeoutPointsService;
import cn.iocoder.yudao.module.takeout.service.points.PointsDeductCalcResult;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.takeout.service.coupon.TakeoutCouponService;
import cn.iocoder.yudao.module.takeout.service.schedule.MerchantScheduleValidateService;
import cn.iocoder.yudao.module.takeout.service.deliverypoint.DeliveryPointService;
import cn.iocoder.yudao.module.takeout.dal.dataobject.deliverypoint.DeliveryPointDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import cn.iocoder.yudao.module.takeout.enums.TakeoutOrderStatusEnum;
import cn.iocoder.yudao.module.takeout.service.message.TakeoutOrderMessageService;
import cn.iocoder.yudao.module.takeout.service.inventory.DishInventoryService;
import org.springframework.data.redis.core.StringRedisTemplate;
import cn.iocoder.yudao.module.takeout.controller.admin.inventory.vo.DishInventoryOperateReqVO;
import cn.iocoder.yudao.module.takeout.framework.order.config.TakeoutOrderProperties;
import cn.iocoder.yudao.module.pay.api.order.PayOrderApi;
import cn.iocoder.yudao.module.pay.api.order.dto.PayOrderCreateReqDTO;
import cn.iocoder.yudao.module.pay.api.order.dto.PayOrderRespDTO;
import cn.iocoder.yudao.module.pay.api.refund.PayRefundApi;
import cn.iocoder.yudao.module.pay.api.refund.dto.PayRefundCreateReqDTO;
import cn.iocoder.yudao.module.pay.enums.order.PayOrderStatusEnum;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.module.takeout.dal.dataobject.coupon.UserCouponDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lunchbox.LunchBoxDO;
import cn.iocoder.yudao.module.takeout.service.cart.CartService;
import cn.iocoder.yudao.module.takeout.service.lunchbox.LunchBoxService;
import cn.iocoder.yudao.module.takeout.util.DishPriceUtils;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.net.NetUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.RandomUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.date.LocalDateTimeUtils.addTime;
import static cn.iocoder.yudao.framework.common.util.date.LocalDateTimeUtils.minusTime;
import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getClientIP;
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

    @Resource
    private OrderItemMapper orderItemMapper;

    @Resource
    private DishService dishService;

    @Resource
    private TakeoutCouponService takeoutCouponService;

    @Resource
    private PayOrderApi payOrderApi;

    @Resource
    private PayRefundApi payRefundApi;

    @Resource
    private CartService cartService;
    @Resource
    private LunchBoxService lunchBoxService;

    @Resource
    private TakeoutOrderProperties takeoutOrderProperties;

    @Resource
    private TakeoutPointsService takeoutPointsService;

    @Resource
    private MemberUserApi memberUserApi;

    @Resource
    private MerchantScheduleValidateService merchantScheduleValidateService;

    @Resource
    private DeliveryPointService deliveryPointService;

    @Resource
    private MerchantService merchantService;

    @Resource
    private DishInventoryService dishInventoryService;

    @Resource
    private TakeoutOrderMessageService takeoutOrderMessageService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    private static final String PICKUP_REMIND_KEY_PREFIX = "takeout:pickup-remind:";
    private static final String CANCEL_REASON_PAY_TIMEOUT = "支付超时，系统自动取消";
    private static final String TIMEOUT_REASON_PICKUP = "超时未取，系统自动关闭";
    private static final String AUTO_CONFIRM_REASON = "超时未确认，系统自动完成取餐";
    private static final Integer STATUS_PENDING_PAYMENT = TakeoutOrderStatusEnum.PENDING_PAYMENT.getStatus();
    private static final Integer STATUS_WAITING_PREP = TakeoutOrderStatusEnum.WAITING_PREP.getStatus();
    private static final Integer STATUS_DELIVERING = TakeoutOrderStatusEnum.DELIVERING.getStatus();
    private static final Integer STATUS_DELIVERED = TakeoutOrderStatusEnum.DELIVERED.getStatus();
    private static final Integer STATUS_COMPLETED = TakeoutOrderStatusEnum.COMPLETED.getStatus();
    private static final Integer STATUS_CANCELED = TakeoutOrderStatusEnum.CANCELED.getStatus();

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
        if (!STATUS_WAITING_PREP.equals(order.getStatus())) {
            throw exception(ORDER_STATUS_INVALID);
        }

        // 记录接单时间，状态仍为待出餐
        OrderDO updateObj = new OrderDO();
        updateObj.setId(id);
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
        if (!STATUS_WAITING_PREP.equals(order.getStatus())) {
            throw exception(ORDER_STATUS_INVALID);
        }

        // 记录开始制作时间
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
        if (!STATUS_WAITING_PREP.equals(order.getStatus())) {
            throw exception(ORDER_STATUS_INVALID);
        }

        // 店长出餐 → 配送中
        OrderDO updateObj = new OrderDO();
        updateObj.setId(id);
        updateObj.setStatus(STATUS_DELIVERING);
        updateObj.setReadyTime(LocalDateTime.now());
        orderMapper.updateById(updateObj);

        log.info("出餐配送：订单ID={}, 订单号={}", order.getId(), order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmDelivered(Long id) {
        OrderDO order = getOrder(id);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        if (!STATUS_DELIVERING.equals(order.getStatus())) {
            throw exception(ORDER_DELIVER_FAIL_STATUS);
        }

        // 配送员送达 → 已送达
        OrderDO updateObj = new OrderDO();
        updateObj.setId(id);
        updateObj.setStatus(STATUS_DELIVERED);
        updateObj.setDeliveredTime(LocalDateTime.now());
        orderMapper.updateById(updateObj);

        takeoutOrderMessageService.sendOrderReadyMessage(order);

        log.info("确认送达：订单ID={}, 订单号={}", order.getId(), order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmCompleted(Long id) {
        OrderDO order = getOrder(id);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        if (!STATUS_DELIVERED.equals(order.getStatus())) {
            throw exception(ORDER_CONFIRM_PICKUP_FAIL_STATUS);
        }

        // 用户确认取餐 → 已完成
        OrderDO updateObj = new OrderDO();
        updateObj.setId(id);
        updateObj.setStatus(STATUS_COMPLETED);
        updateObj.setCompletedTime(LocalDateTime.now());
        orderMapper.updateById(updateObj);

        takeoutPointsService.grantOrderCompletePoints(order);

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
            !STATUS_WAITING_PREP.equals(order.getStatus())) {
            throw exception(ORDER_STATUS_INVALID);
        }

        // 更新为已取消
        doCancelOrder(order, cancelReason);
    }

    private void doCancelOrder(OrderDO order, String cancelReason) {
        Integer previousStatus = order.getStatus();
        OrderDO updateObj = new OrderDO();
        updateObj.setId(order.getId());
        updateObj.setStatus(STATUS_CANCELED);
        updateObj.setCanceledTime(LocalDateTime.now());
        updateObj.setCancelReason(cancelReason);
        orderMapper.updateById(updateObj);

        takeoutPointsService.restorePointsOnCancel(order.getUserId(), order.getId());
        takeoutCouponService.restoreCouponOnCancel(order.getUserId(), order.getId(), order.getCouponId());
        restoreOrderItemsStock(order);
        // 已支付待出餐：发起支付退款
        if (STATUS_WAITING_PREP.equals(previousStatus)
                && order.getPayOrderId() != null
                && order.getTotalAmount() != null
                && order.getTotalAmount() > 0) {
            createPayRefund(order, cancelReason != null ? cancelReason : "订单取消退款");
        }

        log.info("订单取消：订单ID={}, 订单号={}, 取消原因={}", order.getId(), order.getOrderNo(), cancelReason);
    }

    private void createPayRefund(OrderDO order, String reason) {
        try {
            payRefundApi.createRefund(new PayRefundCreateReqDTO()
                    .setAppKey(takeoutOrderProperties.getPayAppKey())
                    .setUserIp(StrUtil.blankToDefault(getClientIP(), NetUtil.getLocalhostStr()))
                    .setUserId(order.getUserId())
                    .setUserType(UserTypeEnum.MEMBER.getValue())
                    .setMerchantOrderId(String.valueOf(order.getId()))
                    .setMerchantRefundId("takeout-cancel-" + order.getId())
                    .setReason(StrUtil.maxLength(reason, 128))
                    .setPrice(order.getTotalAmount())).checkError();
            log.info("订单退款已发起：orderId={}, payOrderId={}, amount={}",
                    order.getId(), order.getPayOrderId(), order.getTotalAmount());
        } catch (Exception e) {
            log.error("订单退款发起失败：orderId={}, payOrderId={}", order.getId(), order.getPayOrderId(), e);
            throw e;
        }
    }

    @Override
    public int timeoutUnpickedOrdersBySystem() {
        return autoConfirmDeliveredOrders();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int autoConfirmDeliveredOrders() {
        List<OrderDO> orders = orderMapper.selectListByStatus(STATUS_DELIVERED);
        if (CollUtil.isEmpty(orders)) {
            return 0;
        }
        int count = 0;
        for (OrderDO order : orders) {
            try {
                if (!shouldAutoConfirmPickup(order)) {
                    continue;
                }
                confirmCompleted(order.getId());
                count++;
            } catch (Throwable e) {
                log.error("[autoConfirmDeliveredOrders][order({}) 自动确认取餐异常]", order.getId(), e);
            }
        }
        return count;
    }

    /**
     * 配送员已确认送达后，满足以下任一条件则自动完成取餐：
     * 1. 当前时间已超过该订单取餐截止时刻（含宽限）
     * 2. 送达后超过配置的时长（默认 3 小时）用户仍未确认
     */
    private boolean shouldAutoConfirmPickup(OrderDO order) {
        if (!STATUS_DELIVERED.equals(order.getStatus()) || order.getDeliveredTime() == null) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime pickupDeadline = resolvePickupDeadline(order);
        if (pickupDeadline != null && now.isAfter(pickupDeadline)) {
            return true;
        }
        Duration afterDelivered = takeoutOrderProperties.getAutoConfirmHoursAfterDelivered();
        if (afterDelivered != null && !afterDelivered.isZero() && !afterDelivered.isNegative()) {
            return order.getDeliveredTime().plus(afterDelivered).isBefore(now);
        }
        return false;
    }

    /** 期望取餐日 + 餐段截止时刻 + 宽限 */
    private LocalDateTime resolvePickupDeadline(OrderDO order) {
        if (order.getExpectedDate() == null) {
            return null;
        }
        LocalTime pickupEnd = resolvePickupEndTime(order.getMealType());
        return order.getExpectedDate()
                .atTime(pickupEnd)
                .plus(takeoutOrderProperties.getPickupGraceAfterEnd());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void timeoutUnpickedOrderOne(OrderDO order) {
        if (order == null || !shouldAutoConfirmPickup(order)) {
            return;
        }
        confirmCompleted(order.getId());
        log.info("订单自动确认取餐：订单ID={}, 订单号={}", order.getId(), order.getOrderNo());
    }

    private LocalTime resolvePickupEndTime(Integer mealType) {
        String endTime = mealType != null && mealType == 2
                ? takeoutOrderProperties.getDinnerPickupEndTime()
                : takeoutOrderProperties.getLunchPickupEndTime();
        return LocalTime.parse(endTime);
    }

    @Override
    public int cancelOrderBySystem() {
        LocalDateTime createExpireBefore = minusTime(takeoutOrderProperties.getPayExpireTime());
        List<OrderDO> orders = orderMapper.selectListPendingPaymentExpired(createExpireBefore);
        if (CollUtil.isEmpty(orders)) {
            return 0;
        }
        int count = 0;
        for (OrderDO order : orders) {
            try {
                cancelOrderBySystemOne(order);
                count++;
            } catch (Throwable e) {
                log.error("[cancelOrderBySystem][order({}) 过期订单异常]", order.getId(), e);
            }
        }
        return count;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrderBySystemOne(OrderDO order) {
        if (order == null || !STATUS_PENDING_PAYMENT.equals(order.getStatus())) {
            return;
        }
        if (order.getPayOrderId() != null) {
            PayOrderRespDTO payOrder = payOrderApi.getOrder(order.getPayOrderId()).getCheckedData();
            if (payOrder != null && PayOrderStatusEnum.isSuccess(payOrder.getStatus())) {
                log.warn("[cancelOrderBySystem][order({}) 支付单已支付（回调延迟），跳过取消]", order.getId());
                return;
            }
        }
        doCancelOrder(order, CANCEL_REASON_PAY_TIMEOUT);
    }

    @Override
    public int sendPickupRemindersBySystem() {
        List<OrderDO> orders = orderMapper.selectListByStatusAndExpectedDateLte(STATUS_DELIVERED, LocalDate.now());
        if (CollUtil.isEmpty(orders)) {
            return 0;
        }
        int count = 0;
        LocalDate today = LocalDate.now();
        for (OrderDO order : orders) {
            try {
                if (!today.equals(order.getExpectedDate())) {
                    continue;
                }
                if (!shouldSendPickupRemind(order)) {
                    continue;
                }
                String key = PICKUP_REMIND_KEY_PREFIX + order.getId();
                if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(key))) {
                    continue;
                }
                takeoutOrderMessageService.sendPickupRemindMessage(order);
                stringRedisTemplate.opsForValue().set(key, "1",
                        takeoutOrderProperties.getPickupGraceAfterEnd().plusHours(6));
                count++;
            } catch (Throwable e) {
                log.error("[sendPickupRemindersBySystem][order({}) 提醒异常]", order.getId(), e);
            }
        }
        return count;
    }

    private boolean shouldSendPickupRemind(OrderDO order) {
        LocalTime pickupEnd = resolvePickupEndTime(order.getMealType());
        LocalTime remindStart = pickupEnd.minus(takeoutOrderProperties.getPickupRemindBeforeEnd());
        LocalTime now = LocalTime.now();
        return !now.isBefore(remindStart) && now.isBefore(pickupEnd.plus(takeoutOrderProperties.getPickupGraceAfterEnd()));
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAppOrder(Long userId, AppOrderCreateReqVO createReqVO) {
        merchantScheduleValidateService.validateOrderMealTime(
                createReqVO.getMerchantId(), createReqVO.getMealType(), createReqVO.getExpectedDate());
        DeliveryPointDO deliveryPoint = deliveryPointService.validateDeliveryPointForOrder(
                createReqVO.getMerchantId(), createReqVO.getDeliveryPointId());
        validateOrderItemsStock(createReqVO);
        OrderPriceCalc priceCalc = calcOrderPrice(userId, createReqVO);
        String deliveryAddress = resolveDeliveryAddress(createReqVO.getDeliveryAddress(), deliveryPoint);

        String orderNo = "TO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + RandomUtil.randomNumbers(4);

        List<OrderItemDTO> itemDTOList = new ArrayList<>();
        for (AppOrderSettlementReqVO.Item item : createReqVO.getItems()) {
            DishDO dish = dishService.getDish(item.getDishId());
            if (dish == null) {
                throw exception(DISH_NOT_EXISTS);
            }
            int subtotal = item.getPrice() * item.getCount();
            String cover = dish.getCoverImages() != null && !dish.getCoverImages().isEmpty()
                    ? dish.getCoverImages().get(0) : null;
            itemDTOList.add(OrderItemDTO.builder()
                    .dishId(dish.getId())
                    .dishName(dish.getName())
                    .dishImage(cover)
                    .dishType(dish.getProductType())
                    .unitPrice(item.getPrice())
                    .quantity(item.getCount())
                    .subtotal(subtotal)
                    .specification(item.getSpecType())
                    .build());
        }

        String notes = createReqVO.getUserRemark() != null ? createReqVO.getUserRemark() : createReqVO.getNotes();
        LocalDateTime autoCancelTime = addTime(takeoutOrderProperties.getPayExpireTime());
        OrderDO order = OrderDO.builder()
                .orderNo(orderNo)
                .merchantId(createReqVO.getMerchantId())
                .lunchBoxId(priceCalc.lunchBoxId)
                .lunchBoxPrice(priceCalc.lunchBoxPrice)
                .lunchBoxCapacity(priceCalc.lunchBoxCapacity)
                .lunchBoxName(priceCalc.lunchBoxName)
                .userId(userId)
                .deliveryPointId(createReqVO.getDeliveryPointId())
                .pickupAddress(deliveryAddress)
                .mealType(createReqVO.getMealType())
                .expectedDate(createReqVO.getExpectedDate())
                .items(itemDTOList)
                .originalAmount(priceCalc.originalAmount)
                .discountAmount(priceCalc.discountAmount)
                .totalAmount(priceCalc.totalAmount)
                .couponId(createReqVO.getCouponId())
                .usedPoints(priceCalc.usedPoints)
                .notes(notes)
                .status(STATUS_PENDING_PAYMENT)
                .autoCancelTime(autoCancelTime)
                .build();
        orderMapper.insert(order);

        for (AppOrderSettlementReqVO.Item item : createReqVO.getItems()) {
            DishDO dish = dishService.getDish(item.getDishId());
            String cover = dish.getCoverImages() != null && !dish.getCoverImages().isEmpty()
                    ? dish.getCoverImages().get(0) : null;
            OrderItemDO orderItem = OrderItemDO.builder()
                    .orderId(order.getId())
                    .lunchBoxId(priceCalc.lunchBoxId)
                    .dishId(item.getDishId())
                    .productType(dish.getProductType())
                    .dishName(dish.getName())
                    .dishImg(cover)
                    .price(item.getPrice())
                    .quantity(item.getCount())
                    .subtotal(item.getPrice() * item.getCount())
                    .specification(item.getSpecType() != null ? item.getSpecType() : "")
                    .merchantCuisineId(dish.getMerchantCuisineId())
                    .build();
            orderItemMapper.insert(orderItem);
        }

        decreaseOrderItemsStock(order, createReqVO);

        if (createReqVO.getCouponId() != null) {
            takeoutCouponService.markCouponUsed(userId, createReqVO.getCouponId(), order.getId());
        }
        if (priceCalc.usedPoints != null && priceCalc.usedPoints > 0) {
            takeoutPointsService.usePoints(userId, priceCalc.usedPoints, order.getId());
        }

        if (priceCalc.totalAmount > 0) {
            createPayOrder(order, itemDTOList);
        } else {
            OrderDO paidUpdate = new OrderDO();
            paidUpdate.setId(order.getId());
            paidUpdate.setStatus(STATUS_WAITING_PREP);
            paidUpdate.setPaymentTime(LocalDateTime.now());
            paidUpdate.setPickupCode(generateUniquePickupCode());
            orderMapper.updateById(paidUpdate);
            order.setStatus(STATUS_WAITING_PREP);
            order.setPickupCode(paidUpdate.getPickupCode());
        }

        // 订餐选定取餐点后，同步写回用户资料默认地址
        if (createReqVO.getDeliveryPointId() != null) {
            try {
                memberUserApi.updateUserDeliveryPointId(userId, createReqVO.getDeliveryPointId()).checkError();
            } catch (Exception e) {
                log.warn("[createAppOrder] 同步用户默认取餐点失败 userId={}, deliveryPointId={}",
                        userId, createReqVO.getDeliveryPointId(), e);
            }
        }
        if (createReqVO.getLunchBoxId() != null) {
            try {
                memberUserApi.updateUserLunchBoxId(userId, createReqVO.getLunchBoxId()).checkError();
            } catch (Exception e) {
                log.warn("[createAppOrder] 同步用户默认餐盒失败 userId={}, lunchBoxId={}",
                        userId, createReqVO.getLunchBoxId(), e);
            }
        }

        try {
            cartService.clearCart(userId);
        } catch (Exception e) {
            log.warn("[createAppOrder] 清空购物车失败 userId={}", userId, e);
        }

        log.info("App 创建订单：orderId={}, orderNo={}, userId={}, payOrderId={}",
                order.getId(), orderNo, userId, order.getPayOrderId());
        return order.getId();
    }

    private void createPayOrder(OrderDO order, List<OrderItemDTO> itemDTOList) {
        String subject = itemDTOList.isEmpty() ? "外卖订单" : itemDTOList.get(0).getDishName();
        subject = StrUtil.maxLength(subject, PayOrderCreateReqDTO.SUBJECT_MAX_LENGTH);
        Long payOrderId = payOrderApi.createOrder(new PayOrderCreateReqDTO()
                .setAppKey(takeoutOrderProperties.getPayAppKey())
                .setUserIp(getClientIP())
                .setUserId(order.getUserId())
                .setUserType(UserTypeEnum.MEMBER.getValue())
                .setMerchantOrderId(String.valueOf(order.getId()))
                .setSubject(subject)
                .setBody("外卖订单")
                .setPrice(order.getTotalAmount())
                .setExpireTime(addTime(takeoutOrderProperties.getPayExpireTime()))).getCheckedData();
        orderMapper.updateById(new OrderDO().setId(order.getId()).setPayOrderId(payOrderId));
        order.setPayOrderId(payOrderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrderPaid(Long id, Long payOrderId) {
        OrderDO order = getOrder(id);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        if (!STATUS_PENDING_PAYMENT.equals(order.getStatus())) {
            if (ObjectUtil.equals(order.getPayOrderId(), payOrderId)) {
                log.warn("[updateOrderPaid][order({}) 已支付，且支付单号相同({})，直接返回]", id, payOrderId);
                return;
            }
            throw exception(ORDER_UPDATE_PAID_FAIL);
        }
        PayOrderRespDTO payOrder = payOrderApi.getOrder(payOrderId).getCheckedData();
        if (payOrder == null || !PayOrderStatusEnum.isSuccess(payOrder.getStatus())) {
            throw exception(ORDER_UPDATE_PAID_FAIL);
        }
        if (!ObjectUtil.equals(payOrder.getMerchantOrderId(), String.valueOf(id))) {
            throw exception(ORDER_UPDATE_PAID_FAIL);
        }
        OrderDO updateObj = new OrderDO();
        updateObj.setId(id);
        updateObj.setStatus(STATUS_WAITING_PREP);
        updateObj.setPayOrderId(payOrderId);
        updateObj.setPaymentTime(LocalDateTime.now());
        updateObj.setPickupCode(generateUniquePickupCode());
        orderMapper.updateById(updateObj);
        log.info("订单支付成功：orderId={}, payOrderId={}", id, payOrderId);
    }

    @Override
    public AppOrderSettlementRespVO settlementAppOrder(Long userId, AppOrderSettlementReqVO settlementReqVO) {
        merchantScheduleValidateService.validateOrderMealTime(
                settlementReqVO.getMerchantId(), settlementReqVO.getMealType(), settlementReqVO.getExpectedDate());
        if (settlementReqVO.getDeliveryPointId() != null) {
            deliveryPointService.validateDeliveryPointForOrder(
                    settlementReqVO.getMerchantId(), settlementReqVO.getDeliveryPointId());
        }
        validateOrderItemsStock(settlementReqVO);
        OrderPriceCalc priceCalc = calcOrderPrice(userId, settlementReqVO);
        AppOrderSettlementRespVO resp = new AppOrderSettlementRespVO();
        resp.setTotalPrice(priceCalc.originalAmount);
        resp.setDiscountPrice(priceCalc.discountAmount);
        resp.setPayPrice(priceCalc.totalAmount);
        AppOrderSettlementRespVO.PriceInfo price = resp.getPrice();
        if (price == null) {
            price = new AppOrderSettlementRespVO.PriceInfo();
            resp.setPrice(price);
        }
        price.setCouponPrice(priceCalc.couponDiscount);
        price.setPointPrice(priceCalc.pointDiscount);
        price.setTotalPrice(priceCalc.originalAmount);
        price.setDishAmount(priceCalc.dishAmount);
        price.setLunchBoxPrice(priceCalc.lunchBoxPrice);
        price.setLunchBoxName(priceCalc.lunchBoxName);
        price.setDiscountPrice(priceCalc.discountAmount);
        price.setPayPrice(priceCalc.totalAmount);
        price.setDeliveryPrice(0);
        resp.setPointInfo(buildPointInfo(userId, priceCalc.originalAmount - priceCalc.couponDiscount));
        resp.setMerchantId(settlementReqVO.getMerchantId());
        MerchantDO merchant = merchantService.getMerchant(settlementReqVO.getMerchantId());
        if (merchant != null) {
            resp.setMerchantName(merchant.getName());
        }
        resp.setTimeSlot(settlementReqVO.getMealType());
        resp.setExpectedDate(settlementReqVO.getExpectedDate());
        resp.setCouponPrice(priceCalc.couponDiscount);
        resp.setPointPrice(priceCalc.pointDiscount);
        resp.setDeliveryPrice(0);
        resp.setRemark(settlementReqVO.getNotes());
        DeliveryPointDO deliveryPoint = null;
        if (settlementReqVO.getDeliveryPointId() != null) {
            deliveryPoint = deliveryPointService.getDeliveryPoint(settlementReqVO.getDeliveryPointId());
            if (deliveryPoint != null) {
                AppOrderSettlementRespVO.DeliveryPointInfo pointInfo = new AppOrderSettlementRespVO.DeliveryPointInfo();
                pointInfo.setId(deliveryPoint.getId());
                pointInfo.setPointName(deliveryPoint.getPointName());
                pointInfo.setAddressDetail(deliveryPoint.getAddressDetail());
                pointInfo.setOpenHours(deliveryPoint.getOpenHours());
                pointInfo.setContactPhone(deliveryPoint.getContactPhone());
                resp.setDeliveryPoint(pointInfo);
            }
        }
        resp.setDeliveryAddress(resolveDeliveryAddress(settlementReqVO.getDeliveryAddress(), deliveryPoint));
        // 商品列表挂在订单第一层；餐段/日期也在第一层，不放入每个菜品
        List<AppOrderSettlementRespVO.ItemInfo> itemInfos = new ArrayList<>();
        for (AppOrderSettlementReqVO.Item item : settlementReqVO.getItems()) {
            DishDO dish = dishService.getDish(item.getDishId());
            AppOrderSettlementRespVO.ItemInfo info = new AppOrderSettlementRespVO.ItemInfo();
            info.setDishId(item.getDishId());
            info.setDishName(dish != null ? dish.getName() : "");
            if (dish != null && dish.getCoverImages() != null && !dish.getCoverImages().isEmpty()) {
                info.setCoverImage(dish.getCoverImages().get(0));
            }
            info.setPrice(item.getPrice());
            info.setCount(item.getCount());
            info.setSubtotal(item.getPrice() != null && item.getCount() != null
                    ? item.getPrice() * item.getCount() : 0);
            info.setSpecType(item.getSpecType());
            info.setSpecName(item.getSpecType());
            info.setInStock(true);
            info.setRemark(item.getRemark());
            itemInfos.add(info);
        }
        resp.setItems(itemInfos);
        return resp;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long repayOrder(Long userId, Long orderId) {
        OrderDO order = getOrder(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw exception(ORDER_NOT_EXISTS);
        }
        if (!STATUS_PENDING_PAYMENT.equals(order.getStatus())) {
            throw exception(ORDER_STATUS_INVALID);
        }
        if (order.getPayOrderId() != null) {
            PayOrderRespDTO payOrder = payOrderApi.getOrder(order.getPayOrderId()).getCheckedData();
            if (payOrder != null) {
                if (PayOrderStatusEnum.isSuccess(payOrder.getStatus())) {
                    updateOrderPaid(orderId, order.getPayOrderId());
                    return order.getPayOrderId();
                }
                if (PayOrderStatusEnum.isWaiting(payOrder.getStatus())) {
                    return order.getPayOrderId();
                }
            }
        }
        List<OrderItemDO> items = orderItemMapper.selectListByOrderId(orderId);
        List<OrderItemDTO> itemDTOList = items.stream().map(item -> OrderItemDTO.builder()
                .dishId(item.getDishId())
                .dishName(item.getDishName())
                .unitPrice(item.getPrice())
                .quantity(item.getQuantity())
                .subtotal(item.getSubtotal())
                .build()).toList();
        createPayOrder(order, itemDTOList);
        return order.getPayOrderId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncOrderPayStatus(Long userId, Long orderId) {
        OrderDO order = getOrder(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw exception(ORDER_NOT_EXISTS);
        }
        if (!STATUS_PENDING_PAYMENT.equals(order.getStatus()) || order.getPayOrderId() == null) {
            return;
        }
        PayOrderRespDTO payOrder = payOrderApi.getOrder(order.getPayOrderId()).getCheckedData();
        if (payOrder != null && PayOrderStatusEnum.isSuccess(payOrder.getStatus())) {
            updateOrderPaid(orderId, order.getPayOrderId());
        }
    }

    private OrderPriceCalc calcOrderPrice(Long userId, AppOrderSettlementReqVO req) {
        LunchBoxDO lunchBox = lunchBoxService.validateEnabledLunchBox(req.getMerchantId(), req.getLunchBoxId());
        // 合并同 dishId+spec 重复行，避免前端把购物车快照重复塞进 items 导致金额按份数倍增
        normalizeSettlementItems(req);
        int dishAmount = 0;
        for (AppOrderSettlementReqVO.Item item : req.getItems()) {
            DishDO dish = dishService.getDish(item.getDishId());
            if (dish == null) {
                throw exception(DISH_NOT_EXISTS);
            }
            if (req.getMerchantId() != null && !req.getMerchantId().equals(dish.getMerchantId())) {
                throw exception(DISH_NOT_EXISTS);
            }
            // 与 cart/list 同一套单价口径；不信任前端传的 price（可能已是小计）
            int unitPrice = DishPriceUtils.resolveUnitPrice(dish, item.getSpecType());
            item.setPrice(unitPrice);
            dishAmount += unitPrice * item.getCount();
        }
        int lunchBoxPrice = lunchBox.getPrice() != null ? lunchBox.getPrice() : 0;
        int originalAmount = dishAmount + lunchBoxPrice;
        int couponDiscount = 0;
        if (req.getCouponId() != null) {
            UserCouponDO coupon = takeoutCouponService.validateAndGetUsableCoupon(
                    userId, req.getCouponId(), req.getMerchantId(), originalAmount);
            couponDiscount = takeoutCouponService.calcDiscountAmount(coupon, originalAmount);
        }
        int afterCoupon = Math.max(originalAmount - couponDiscount, 0);
        PointsDeductCalcResult pointResult = takeoutPointsService.calcDeductAmount(
                userId, afterCoupon, req.getUsePoints());
        int pointDiscount = pointResult.getDeductAmount();
        int discountAmount = couponDiscount + pointDiscount;
        int totalAmount = Math.max(originalAmount - discountAmount, 0);
        return new OrderPriceCalc(dishAmount, lunchBoxPrice, lunchBox.getId(), lunchBox.getName(),
                lunchBox.getCapacity(), originalAmount, couponDiscount, pointDiscount, discountAmount,
                totalAmount, pointResult.getUsePoints());
    }

    /**
     * 按 dishId + specType 合并重复明细，数量相加。防止 calculate-pay 请求里同源商品多行导致金额倍增。
     */
    private void normalizeSettlementItems(AppOrderSettlementReqVO req) {
        if (req.getItems() == null || req.getItems().size() <= 1) {
            return;
        }
        Map<String, AppOrderSettlementReqVO.Item> merged = new LinkedHashMap<>();
        for (AppOrderSettlementReqVO.Item item : req.getItems()) {
            if (item == null || item.getDishId() == null) {
                continue;
            }
            String spec = StrUtil.blankToDefault(item.getSpecType(), "");
            String key = item.getDishId() + "\0" + spec;
            AppOrderSettlementReqVO.Item exist = merged.get(key);
            if (exist == null) {
                merged.put(key, item);
                continue;
            }
            int a = exist.getCount() == null ? 0 : exist.getCount();
            int b = item.getCount() == null ? 0 : item.getCount();
            exist.setCount(a + b);
            if (StrUtil.isBlank(exist.getRemark()) && StrUtil.isNotBlank(item.getRemark())) {
                exist.setRemark(item.getRemark());
            }
        }
        req.setItems(new ArrayList<>(merged.values()));
    }

    private AppOrderSettlementRespVO.PointInfo buildPointInfo(Long userId, int orderAmountAfterCoupon) {
        AppOrderSettlementRespVO.PointInfo pointInfo = new AppOrderSettlementRespVO.PointInfo();
        MemberUserRespDTO user = memberUserApi.getUser(userId).getCheckedData();
        int balance = user != null && user.getPoint() != null ? user.getPoint() : 0;
        pointInfo.setBalance(balance);
        // 外卖固定：积分可抵扣，100 积分 = 1 元（每积分抵 1 分）
        int unitPrice = cn.iocoder.yudao.module.takeout.service.points.TakeoutPointsServiceImpl.TAKEOUT_POINT_UNIT_PRICE_FEN;
        pointInfo.setEnabled(true);
        pointInfo.setUnitPrice(unitPrice);
        if (balance <= 0 || orderAmountAfterCoupon <= 0) {
            pointInfo.setMaxUsePoints(0);
            return pointInfo;
        }
        int maxDeduct = Math.min(orderAmountAfterCoupon, balance * unitPrice);
        pointInfo.setMaxUsePoints(maxDeduct / unitPrice);
        return pointInfo;
    }

    private String resolveDeliveryAddress(String deliveryAddress, DeliveryPointDO point) {
        if (StrUtil.isNotBlank(deliveryAddress)) {
            return deliveryAddress.trim();
        }
        return buildPickupAddressSnapshot(point);
    }

    private String buildPickupAddressSnapshot(DeliveryPointDO point) {
        if (point == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        if (StrUtil.isNotBlank(point.getPointName())) {
            sb.append(point.getPointName()).append(' ');
        }
        if (StrUtil.isNotBlank(point.getProvince())) {
            sb.append(point.getProvince());
        }
        if (StrUtil.isNotBlank(point.getCity())) {
            sb.append(point.getCity());
        }
        if (StrUtil.isNotBlank(point.getDistrict())) {
            sb.append(point.getDistrict());
        }
        if (StrUtil.isNotBlank(point.getAddressDetail())) {
            sb.append(point.getAddressDetail());
        }
        return sb.toString().trim();
    }

    private void validateOrderItemsStock(AppOrderSettlementReqVO req) {
        for (AppOrderSettlementReqVO.Item item : req.getItems()) {
            if (!dishInventoryService.checkStockAvailable(req.getMerchantId(), item.getDishId(),
                    req.getDeliveryPointId(), req.getExpectedDate(), req.getMealType(), item.getCount())) {
                throw exception(INVENTORY_NOT_ENOUGH);
            }
        }
    }

    private void decreaseOrderItemsStock(OrderDO order, AppOrderSettlementReqVO req) {
        for (AppOrderSettlementReqVO.Item item : req.getItems()) {
            DishInventoryOperateReqVO operateReqVO = new DishInventoryOperateReqVO();
            operateReqVO.setMerchantId(order.getMerchantId());
            operateReqVO.setDishId(item.getDishId());
            operateReqVO.setDeliveryPointId(order.getDeliveryPointId());
            operateReqVO.setInventoryDate(order.getExpectedDate());
            operateReqVO.setTimeSlot(order.getMealType());
            operateReqVO.setQuantity(item.getCount());
            operateReqVO.setReason("订单创建扣减，订单号=" + order.getOrderNo());
            dishInventoryService.decreaseStock(operateReqVO);
        }
    }

    private void restoreOrderItemsStock(OrderDO order) {
        List<OrderItemDO> items = orderItemMapper.selectListByOrderId(order.getId());
        if (CollUtil.isEmpty(items)) {
            return;
        }
        for (OrderItemDO item : items) {
            DishInventoryOperateReqVO operateReqVO = new DishInventoryOperateReqVO();
            operateReqVO.setMerchantId(order.getMerchantId());
            operateReqVO.setDishId(item.getDishId());
            operateReqVO.setDeliveryPointId(order.getDeliveryPointId());
            operateReqVO.setInventoryDate(order.getExpectedDate());
            operateReqVO.setTimeSlot(order.getMealType());
            operateReqVO.setQuantity(item.getQuantity());
            operateReqVO.setReason("订单取消恢复，订单号=" + order.getOrderNo());
            try {
                dishInventoryService.increaseStock(operateReqVO);
            } catch (Exception ex) {
                log.warn("[restoreOrderItemsStock][order({}) dish({}) 恢复库存失败]", order.getId(), item.getDishId(), ex);
            }
        }
    }

    private static class OrderPriceCalc {
        private final int dishAmount;
        private final int lunchBoxPrice;
        private final Long lunchBoxId;
        private final String lunchBoxName;
        private final Integer lunchBoxCapacity;
        private final int originalAmount;
        private final int couponDiscount;
        private final int pointDiscount;
        private final int discountAmount;
        private final int totalAmount;
        private final Integer usedPoints;

        private OrderPriceCalc(int dishAmount, int lunchBoxPrice, Long lunchBoxId, String lunchBoxName,
                               Integer lunchBoxCapacity, int originalAmount, int couponDiscount, int pointDiscount,
                               int discountAmount, int totalAmount, Integer usedPoints) {
            this.dishAmount = dishAmount;
            this.lunchBoxPrice = lunchBoxPrice;
            this.lunchBoxId = lunchBoxId;
            this.lunchBoxName = lunchBoxName;
            this.lunchBoxCapacity = lunchBoxCapacity;
            this.originalAmount = originalAmount;
            this.couponDiscount = couponDiscount;
            this.pointDiscount = pointDiscount;
            this.discountAmount = discountAmount;
            this.totalAmount = totalAmount;
            this.usedPoints = usedPoints;
        }
    }

    @Override
    public List<OrderItemDO> getOrderItemList(Long orderId) {
        return orderItemMapper.selectListByOrderId(orderId);
    }

    @Override
    public Map<String, Long> getOrderCountMapByUserId(Long userId) {
        Map<String, Long> map = new HashMap<>();
        map.put("all", orderMapper.selectCountByUserIdAndStatus(userId, null));
        map.put("unpaid", orderMapper.selectCountByUserIdAndStatus(userId, STATUS_PENDING_PAYMENT));
        map.put("waitingPrep", orderMapper.selectCountByUserIdAndStatus(userId, STATUS_WAITING_PREP));
        map.put("delivering", orderMapper.selectCountByUserIdAndStatus(userId, STATUS_DELIVERING));
        map.put("delivered", orderMapper.selectCountByUserIdAndStatus(userId, STATUS_DELIVERED));
        map.put("completed", orderMapper.selectCountByUserIdAndStatus(userId, STATUS_COMPLETED));
        map.put("cancelled", orderMapper.selectCountByUserIdAndStatus(userId, STATUS_CANCELED));
        return map;
    }

    @Override
    public OrderDO getOrderByPickupCode(String pickupCode) {
        if (pickupCode == null || pickupCode.isBlank()) {
            return null;
        }
        return orderMapper.selectByPickupCode(pickupCode.trim());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pickUpOrderByPickupCode(String pickupCode) {
        OrderDO order = getOrderByPickupCode(pickupCode);
        if (order == null) {
            throw exception(ORDER_PICKUP_CODE_INVALID);
        }
        if (!STATUS_DELIVERING.equals(order.getStatus())) {
            throw exception(ORDER_DELIVER_FAIL_STATUS);
        }
        confirmDelivered(order.getId());
    }

    private String generateUniquePickupCode() {
        for (int i = 0; i < 5; i++) {
            String code = RandomUtil.randomNumbers(6);
            if (orderMapper.selectByPickupCode(code) == null) {
                return code;
            }
        }
        return RandomUtil.randomNumbers(8);
    }

    @Override
    public OrderDO getOrderByMerchantPickupCode(Long merchantId, String pickupCode) {
        OrderDO order = getOrderByPickupCode(pickupCode);
        if (order == null) {
            throw exception(ORDER_PICKUP_CODE_INVALID);
        }
        if (merchantId != null && order.getMerchantId() != null && !merchantId.equals(order.getMerchantId())) {
            throw exception(ORDER_NOT_BELONG_MERCHANT);
        }
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pickUpOrderByMerchantPickupCode(Long merchantId, String pickupCode) {
        OrderDO order = getOrderByMerchantPickupCode(merchantId, pickupCode);
        if (!STATUS_DELIVERING.equals(order.getStatus())) {
            throw exception(ORDER_DELIVER_FAIL_STATUS);
        }
        confirmDelivered(order.getId());
    }

    @Override
    public OrderSummaryRespVO getOrderSummary(OrderPageReqVO reqVO) {
        OrderSummaryRespVO summary = new OrderSummaryRespVO();
        summary.setOrderCount(orderMapper.selectCountByQuery(reqVO));
        summary.setPayAmount(orderMapper.selectPayAmountByQuery(reqVO));
        summary.setUnpaidCount(orderMapper.selectCountByQueryAndStatus(reqVO, STATUS_PENDING_PAYMENT));
        summary.setReadyCount(orderMapper.selectCountByQueryAndStatus(reqVO, STATUS_DELIVERED));
        summary.setCompletedCount(orderMapper.selectCountByQueryAndStatus(reqVO, STATUS_COMPLETED));
        return summary;
    }

    private static final List<Integer> PAID_STATUSES = List.of(1, 2, 3, 4, 6);

    @Override
    public List<OrderTrendItemRespVO> getOrderTrend(Long merchantId, Integer days) {
        int rangeDays = normalizeStatDays(days);
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(rangeDays - 1L);
        List<OrderDO> orders = orderMapper.selectListByExpectedDateRange(merchantId, start, end);
        Map<LocalDate, List<OrderDO>> grouped = orders.stream()
                .filter(order -> order.getExpectedDate() != null)
                .collect(Collectors.groupingBy(OrderDO::getExpectedDate));

        List<OrderTrendItemRespVO> items = new ArrayList<>(rangeDays);
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            List<OrderDO> dayOrders = grouped.getOrDefault(date, Collections.emptyList());
            long orderCount = dayOrders.stream()
                    .filter(order -> order.getStatus() != null && order.getStatus() != 5)
                    .count();
            long payAmount = dayOrders.stream()
                    .filter(order -> order.getStatus() != null && PAID_STATUSES.contains(order.getStatus()))
                    .mapToLong(order -> order.getTotalAmount() != null ? order.getTotalAmount() : 0L)
                    .sum();
            items.add(new OrderTrendItemRespVO(date, orderCount, payAmount));
        }
        return items;
    }

    @Override
    public List<OrderDeliveryPointStatItemRespVO> getOrderDeliveryPointStat(Long merchantId, Integer days) {
        int rangeDays = normalizeStatDays(days);
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(rangeDays - 1L);
        List<OrderDO> orders = orderMapper.selectListByExpectedDateRange(merchantId, start, end);
        Map<Long, List<OrderDO>> grouped = orders.stream()
                .filter(order -> order.getDeliveryPointId() != null)
                .filter(order -> order.getStatus() != null && order.getStatus() != 5)
                .collect(Collectors.groupingBy(OrderDO::getDeliveryPointId));

        List<OrderDeliveryPointStatItemRespVO> items = new ArrayList<>();
        for (Map.Entry<Long, List<OrderDO>> entry : grouped.entrySet()) {
            Long deliveryPointId = entry.getKey();
            List<OrderDO> pointOrders = entry.getValue();
            OrderDeliveryPointStatItemRespVO item = new OrderDeliveryPointStatItemRespVO();
            item.setDeliveryPointId(deliveryPointId);
            item.setOrderCount((long) pointOrders.size());
            item.setPayAmount(pointOrders.stream()
                    .filter(order -> PAID_STATUSES.contains(order.getStatus()))
                    .mapToLong(order -> order.getTotalAmount() != null ? order.getTotalAmount() : 0L)
                    .sum());
            DeliveryPointDO point = deliveryPointService.getDeliveryPoint(deliveryPointId);
            item.setDeliveryPointName(point != null ? point.getPointName() : "取餐点#" + deliveryPointId);
            items.add(item);
        }
        items.sort(Comparator.comparing(OrderDeliveryPointStatItemRespVO::getOrderCount).reversed());
        return items;
    }

    private int normalizeStatDays(Integer days) {
        if (days == null || days < 1) {
            return 7;
        }
        return Math.min(days, 31);
    }

}
