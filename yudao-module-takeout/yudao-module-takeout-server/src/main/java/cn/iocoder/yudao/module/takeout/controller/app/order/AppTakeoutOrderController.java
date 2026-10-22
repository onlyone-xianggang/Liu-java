package cn.iocoder.yudao.module.takeout.controller.app.order;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.app.order.vo.*;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderItemDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.deliverypoint.DeliveryPointDO;
import cn.iocoder.yudao.module.takeout.service.order.OrderService;
import cn.iocoder.yudao.module.takeout.service.order.OrderLikeService;
import cn.iocoder.yudao.module.takeout.service.inventory.DishInventoryService;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import cn.iocoder.yudao.module.takeout.service.deliverypoint.DeliveryPointService;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderLikeDO;
import cn.iocoder.yudao.module.pay.api.notify.dto.PayOrderNotifyReqDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 外卖订单")
@RestController
@RequestMapping("/takeout/order")
@Validated
@Slf4j
public class AppTakeoutOrderController {

    @Resource
    private OrderService orderService;

    @Resource
    private OrderLikeService orderLikeService;

    @Resource
    private DishInventoryService dishInventoryService;

    @Resource
    private MerchantService merchantService;

    @Resource
    private DeliveryPointService deliveryPointService;

    @PostMapping("/settlement")
    @Operation(summary = "获得订单结算信息（选择优惠券/积分后请重调本接口刷新 payPrice）")
    public CommonResult<AppOrderSettlementRespVO> settlementOrder(@Valid @RequestBody AppOrderSettlementReqVO settlementReqVO) {
        return success(orderService.settlementAppOrder(getLoginUserId(), settlementReqVO));
    }

    @PostMapping("/calculate-pay")
    @Operation(summary = "选择优惠券或积分后重算应付金额",
            description = "与 /settlement 相同：Body 传 couponId、usePoints，读响应 payPrice / price.couponPrice / price.pointPrice")
    public CommonResult<AppOrderSettlementRespVO> calculatePay(@Valid @RequestBody AppOrderSettlementReqVO settlementReqVO) {
        return success(orderService.settlementAppOrder(getLoginUserId(), settlementReqVO));
    }

    @PostMapping("/create")
    @Operation(summary = "创建订单")
    public CommonResult<AppOrderCreateRespVO> createOrder(@Valid @RequestBody AppOrderCreateReqVO createReqVO) {
        Long userId = getLoginUserId();
        Long orderId = orderService.createAppOrder(userId, createReqVO);
        OrderDO order = orderService.getOrder(orderId);
        AppOrderCreateRespVO respVO = new AppOrderCreateRespVO();
        respVO.setId(order.getId());
        respVO.setOrderNo(order.getOrderNo());
        respVO.setPayOrderId(order.getPayOrderId());
        return success(respVO);
    }

    @PutMapping("/repay")
    @Operation(summary = "待支付订单重新发起支付")
    @Parameter(name = "id", description = "订单编号", required = true, example = "1024")
    public CommonResult<AppOrderCreateRespVO> repayOrder(@RequestParam("id") Long id) {
        Long userId = getLoginUserId();
        Long payOrderId = orderService.repayOrder(userId, id);
        OrderDO order = orderService.getOrder(id);
        AppOrderCreateRespVO respVO = new AppOrderCreateRespVO();
        respVO.setId(order.getId());
        respVO.setOrderNo(order.getOrderNo());
        respVO.setPayOrderId(payOrderId);
        return success(respVO);
    }

    @PostMapping("/update-paid")
    @Operation(summary = "更新订单为已支付")
    @PermitAll
    public CommonResult<Boolean> updateOrderPaid(@RequestBody PayOrderNotifyReqDTO notifyReqDTO) {
        orderService.updateOrderPaid(Long.valueOf(notifyReqDTO.getMerchantOrderId()), notifyReqDTO.getPayOrderId());
        return success(true);
    }

    @PutMapping("/sync-pay-status")
    @Operation(summary = "同步订单支付状态（支付回调补偿）")
    @Parameter(name = "id", description = "订单编号", required = true, example = "1024")
    public CommonResult<Boolean> syncPayStatus(@RequestParam("id") Long id) {
        orderService.syncOrderPayStatus(getLoginUserId(), id);
        return success(true);
    }

    @GetMapping("/get-detail")
    @Operation(summary = "获得订单详情")
    @Parameter(name = "id", description = "订单编号", required = true, example = "1024")
    public CommonResult<AppOrderDetailRespVO> getOrderDetail(@RequestParam("id") Long id) {
        Long userId = getLoginUserId();
        
        OrderDO order = orderService.getOrder(id);
        if (order == null || !order.getUserId().equals(userId)) {
            return success(null);
        }

        AppOrderDetailRespVO respVO = BeanUtils.toBean(order, AppOrderDetailRespVO.class);
        respVO.setStatusName(getStatusName(order.getStatus()));
        respVO.setMealTypeName(order.getMealType() != null && order.getMealType() == 2 ? "晚餐" : "午餐");
        respVO.setPickupAddress(order.getPickupAddress());
        respVO.setDeliveryAddress(order.getPickupAddress());

        if (order.getMerchantId() != null) {
            MerchantDO merchant = merchantService.getMerchant(order.getMerchantId());
            if (merchant != null) {
                respVO.setMerchantName(merchant.getName());
                respVO.setMerchantPhone(merchant.getContactPhone());
            }
        }

        if (order.getDeliveryPointId() != null) {
            DeliveryPointDO point = deliveryPointService.getDeliveryPoint(order.getDeliveryPointId());
            if (point != null) {
                respVO.setDeliveryPointName(point.getPointName());
                respVO.setDeliveryPointAddress(point.getAddressDetail());
                respVO.setDeliveryPointPhone(point.getContactPhone());
            }
        }

        List<OrderItemDO> orderItems = orderService.getOrderItemList(order.getId());
        respVO.setItems(orderItems.stream().map(item -> {
            AppOrderDetailRespVO.OrderItemDetail detail = new AppOrderDetailRespVO.OrderItemDetail();
            detail.setOrderItemId(item.getId());
            detail.setDishId(item.getDishId());
            detail.setDishName(item.getDishName());
            detail.setCoverImage(item.getDishImg());
            detail.setCount(item.getQuantity());
            detail.setPrice(item.getPrice());
            detail.setSubtotal(item.getSubtotal());
            detail.setSpecType(item.getSpecification());
            return detail;
        }).collect(Collectors.toList()));
        
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得订单分页")
    public CommonResult<PageResult<AppOrderPageRespVO>> getOrderPage(@Valid AppOrderPageReqVO pageReqVO) {
        Long userId = getLoginUserId();
        
        // 构建查询条件，加上用户ID过滤
        cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderPageReqVO adminPageReqVO =
                BeanUtils.toBean(pageReqVO, cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderPageReqVO.class);
        adminPageReqVO.setUserId(userId);

        PageResult<OrderDO> pageResult = orderService.getOrderPage(adminPageReqVO);

        List<AppOrderPageRespVO> list = pageResult.getList().stream().map(order -> {
            AppOrderPageRespVO vo = BeanUtils.toBean(order, AppOrderPageRespVO.class);
            vo.setPayPrice(order.getTotalAmount());
            vo.setOriginalAmount(order.getOriginalAmount());
            vo.setDiscountAmount(order.getDiscountAmount());
            vo.setUsedPoints(order.getUsedPoints());
            vo.setPickupAddress(order.getPickupAddress());
            vo.setPickupCode(order.getPickupCode());
            if (order.getDeliveryPointId() != null) {
                DeliveryPointDO point = deliveryPointService.getDeliveryPoint(order.getDeliveryPointId());
                if (point != null) {
                    vo.setDeliveryPointName(point.getPointName());
                }
            }
            vo.setStatusName(getStatusName(order.getStatus()));
            List<OrderItemDO> items = orderService.getOrderItemList(order.getId());
            vo.setProductCount(items.stream().mapToInt(OrderItemDO::getQuantity).sum());
            vo.setItems(items.stream().limit(3).map(item -> {
                AppOrderPageRespVO.OrderItemInfo info = new AppOrderPageRespVO.OrderItemInfo();
                info.setOrderItemId(item.getId());
                info.setDishId(item.getDishId());
                info.setDishName(item.getDishName());
                info.setCoverImage(item.getDishImg());
                info.setCount(item.getQuantity());
                info.setPrice(item.getPrice());
                return info;
            }).collect(Collectors.toList()));
            return vo;
        }).toList();
        
        return success(new PageResult<>(list, pageResult.getTotal()));
    }

    @GetMapping("/get-count")
    @Operation(summary = "获得订单数量统计")
    public CommonResult<Map<String, Long>> getOrderCount() {
        Long userId = getLoginUserId();
        
        // TODO: 实现订单数量统计
        // 统计各个状态的订单数量
        
        return success(orderService.getOrderCountMapByUserId(userId));
    }

    @PutMapping("/cancel")
    @Operation(summary = "取消订单")
    @Parameter(name = "id", description = "订单编号", required = true, example = "1024")
    public CommonResult<Boolean> cancelOrder(@RequestParam("id") Long id) {
        Long userId = getLoginUserId();
        
        OrderDO order = orderService.getOrder(id);
        if (order == null || !order.getUserId().equals(userId)) {
            return success(false);
        }
        
        // 只有待支付和已支付状态的订单可以取消
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            return success(false);
        }
        
        orderService.cancelOrder(id, "用户主动取消");
        return success(true);
    }

    @PutMapping("/confirm-receipt")
    @Operation(summary = "确认收货")
    @Parameter(name = "id", description = "订单编号", required = true, example = "1024")
    public CommonResult<Boolean> confirmReceipt(@RequestParam("id") Long id) {
        Long userId = getLoginUserId();
        
        OrderDO order = orderService.getOrder(id);
        if (order == null || !order.getUserId().equals(userId)) {
            return success(false);
        }
        
        // 只有已送达状态的订单可以确认取餐
        if (order.getStatus() != 3) {
            return success(false);
        }
        
        orderService.confirmCompleted(id);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除订单")
    @Parameter(name = "id", description = "订单编号", required = true, example = "1024")
    public CommonResult<Boolean> deleteOrder(@RequestParam("id") Long id) {
        Long userId = getLoginUserId();
        
        OrderDO order = orderService.getOrder(id);
        if (order == null || !order.getUserId().equals(userId)) {
            return success(false);
        }
        
        // 只有已完成、已取消的订单可以删除
        if (order.getStatus() != 4 && order.getStatus() != 5) {
            return success(false);
        }
        
        orderService.deleteOrder(id);
        return success(true);
    }

    @PostMapping("/like")
    @Operation(summary = "订单点赞/踩")
    @Parameter(name = "orderId", description = "订单ID", required = true, example = "1024")
    @Parameter(name = "likeType", description = "操作类型（1点赞/2踩）", required = true, example = "1")
    @Parameter(name = "rating", description = "评分（1.0-5.0分）", example = "4.5")
    @Parameter(name = "comment", description = "评价内容", example = "味道不错，服务很好！")
    public CommonResult<Boolean> likeOrder(
            @RequestParam("orderId") Long orderId,
            @RequestParam("likeType") Integer likeType,
            @RequestParam(value = "rating", required = false) BigDecimal rating,
            @RequestParam(value = "comment", required = false) String comment) {
        
        Long userId = getLoginUserId();
        
        try {
            boolean success = orderLikeService.likeOrder(orderId, userId, likeType, rating, comment);
            return success(success);
        } catch (Exception e) {
            log.error("订单点赞失败，订单ID: {}, 用户ID: {}, 操作类型: {}", orderId, userId, likeType, e);
            return success(false);
        }
    }

    @DeleteMapping("/unlike")
    @Operation(summary = "取消点赞/踩")
    @Parameter(name = "orderId", description = "订单ID", required = true, example = "1024")
    public CommonResult<Boolean> unlikeOrder(@RequestParam("orderId") Long orderId) {
        Long userId = getLoginUserId();
        
        try {
            boolean success = orderLikeService.unlikeOrder(orderId, userId);
            return success(success);
        } catch (Exception e) {
            log.error("取消订单点赞失败，订单ID: {}, 用户ID: {}", orderId, userId, e);
            return success(false);
        }
    }

    @GetMapping("/like-status")
    @Operation(summary = "获取订单点赞状态")
    @Parameter(name = "orderId", description = "订单ID", required = true, example = "1024")
    public CommonResult<Map<String, Object>> getOrderLikeStatus(@RequestParam("orderId") Long orderId) {
        Long userId = getLoginUserId();
        
        OrderDO order = orderService.getOrder(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            return success(Map.of("hasLiked", false, "likeType", 0, "rating", null));
        }
        
        OrderLikeDO orderLike = orderLikeService.getUserOrderLikeStatus(orderId, userId);
        
        Map<String, Object> result = Map.of(
            "hasLiked", orderLike != null,
            "likeType", orderLike != null ? orderLike.getLikeType() : 0,
            "rating", orderLike != null ? orderLike.getRating() : null,
            "comment", orderLike != null ? orderLike.getComment() : null
        );
        
        return success(result);
    }

    private static String getStatusName(Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case 0 -> "待支付";
            case 1 -> "待出餐";
            case 2 -> "配送中";
            case 3 -> "已送达";
            case 4 -> "已完成";
            case 5 -> "已取消";
            default -> "未知";
        };
    }

}