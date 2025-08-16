package cn.iocoder.yudao.module.takeout.controller.app.order;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.app.order.vo.*;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.takeout.service.order.OrderService;
import cn.iocoder.yudao.module.takeout.service.order.OrderLikeService;
import cn.iocoder.yudao.module.takeout.service.inventory.DishInventoryService;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import cn.iocoder.yudao.module.takeout.service.deliverypoint.DeliveryPointService;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderLikeDO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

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
    @Operation(summary = "获得订单结算信息")
    public CommonResult<AppOrderSettlementRespVO> settlementOrder(@Valid @RequestBody AppOrderSettlementReqVO settlementReqVO) {
        Long userId = getLoginUserId();
        
        // TODO: 实现订单结算逻辑
        // 1. 计算商品总价
        // 2. 计算优惠金额
        // 3. 计算配送费
        // 4. 检查库存
        // 5. 返回结算信息
        
        AppOrderSettlementRespVO respVO = new AppOrderSettlementRespVO();
        
        // 这里是示例逻辑，实际应该调用价格计算服务
        int totalPrice = settlementReqVO.getItems().stream()
                .mapToInt(item -> item.getPrice() * item.getCount())
                .sum();
        
        respVO.setTotalPrice(totalPrice);
        respVO.setDiscountPrice(0);
        respVO.setDeliveryPrice(0);
        respVO.setPayPrice(totalPrice);
        
        return success(respVO);
    }

    @PostMapping("/create")
    @Operation(summary = "创建订单")
    public CommonResult<AppOrderCreateRespVO> createOrder(@Valid @RequestBody AppOrderCreateReqVO createReqVO) {
        Long userId = getLoginUserId();
        
        // TODO: 实现订单创建逻辑
        // 1. 验证用户登录状态
        // 2. 验证商家营业状态
        // 3. 验证菜品状态和库存
        // 4. 验证取餐点
        // 5. 扣减库存
        // 6. 创建订单
        // 7. 创建支付订单
        
        // 这里是示例代码，实际应该调用 OrderService 的创建方法
        AppOrderCreateRespVO respVO = new AppOrderCreateRespVO();
        respVO.setId(System.currentTimeMillis()); // 示例ID
        respVO.setOrderNo("TO" + System.currentTimeMillis());
        respVO.setPayOrderId(System.currentTimeMillis() + 1000); // 示例支付订单ID
        
        return success(respVO);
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
        
        // 获取商家信息
        if (order.getMerchantId() != null) {
            merchantService.getMerchant(order.getMerchantId());
            // 设置商家名称等信息
        }
        
        // 获取取餐点信息
        if (order.getDeliveryPointId() != null) {
            deliveryPointService.getDeliveryPoint(order.getDeliveryPointId());
            // 设置取餐点信息
        }
        
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得订单分页")
    public CommonResult<PageResult<AppOrderPageRespVO>> getOrderPage(@Valid AppOrderPageReqVO pageReqVO) {
        Long userId = getLoginUserId();
        
        // 构建查询条件，加上用户ID过滤
        cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderPageReqVO adminPageReqVO = 
                BeanUtils.toBean(pageReqVO, cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderPageReqVO.class);
        // adminPageReqVO.setUserId(userId); // 需要在 OrderPageReqVO 中添加 userId 字段
        
        PageResult<OrderDO> pageResult = orderService.getOrderPage(adminPageReqVO);
        
        // 过滤当前用户的订单
        List<AppOrderPageRespVO> list = pageResult.getList().stream()
                .filter(order -> order.getUserId().equals(userId))
                .map(order -> BeanUtils.toBean(order, AppOrderPageRespVO.class))
                .toList();
        
        return success(new PageResult<>(list, pageResult.getTotal()));
    }

    @GetMapping("/get-count")
    @Operation(summary = "获得订单数量统计")
    public CommonResult<Map<String, Long>> getOrderCount() {
        Long userId = getLoginUserId();
        
        // TODO: 实现订单数量统计
        // 统计各个状态的订单数量
        
        Map<String, Long> countMap = Map.of(
            "all", 0L,
            "unpaid", 0L,
            "paid", 0L,
            "preparing", 0L,
            "ready", 0L,
            "completed", 0L,
            "cancelled", 0L
        );
        
        return success(countMap);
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
        
        // TODO: 实现订单取消逻辑
        // 1. 更新订单状态
        // 2. 释放库存
        // 3. 处理退款（如果已支付）
        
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
        
        // 只有待取餐状态的订单可以确认收货
        if (order.getStatus() != 3) {
            return success(false);
        }
        
        // TODO: 实现确认收货逻辑
        // orderService.confirmReceipt(id);
        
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

}