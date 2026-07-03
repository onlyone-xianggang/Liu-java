package cn.iocoder.yudao.module.takeout.controller.admin.order;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderDeliveryPointStatItemRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderSummaryRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderTrendItemRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.deliverypoint.DeliveryPointDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderItemDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderItemDTO;
import cn.iocoder.yudao.module.takeout.service.deliverypoint.DeliveryPointService;
import cn.iocoder.yudao.module.takeout.service.order.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 外卖订单")
@RestController
@RequestMapping("/takeout/order")
@Validated
@Slf4j
public class OrderController {

    private static final String[] STATUS_NAMES = {
            "待支付", "待出餐", "配送中", "已送达", "已完成", "已取消"
    };

    @Resource
    private OrderService orderService;

    @Resource
    private DeliveryPointService deliveryPointService;

    @GetMapping("/get")
    @Operation(summary = "获得订单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:order:query')")
    public CommonResult<OrderRespVO> getOrder(@RequestParam("id") Long id) {
        OrderDO order = orderService.getOrder(id);
        return success(convertOrderDetail(order));
    }

    @GetMapping("/get-by-no")
    @Operation(summary = "根据订单号获得订单")
    @Parameter(name = "orderNo", description = "订单号", required = true, example = "T202501010001")
    @PreAuthorize("@ss.hasPermission('takeout:order:query')")
    public CommonResult<OrderRespVO> getOrderByOrderNo(@RequestParam("orderNo") String orderNo) {
        OrderDO order = orderService.getOrderByOrderNo(orderNo);
        return success(convertOrderDetail(order));
    }

    @GetMapping("/summary")
    @Operation(summary = "获得订单统计")
    @PreAuthorize("@ss.hasPermission('takeout:order:query')")
    public CommonResult<OrderSummaryRespVO> getOrderSummary(
            @Valid OrderPageReqVO pageReqVO) {
        return success(orderService.getOrderSummary(pageReqVO));
    }

    @GetMapping("/trend")
    @Operation(summary = "获得近 N 日订单趋势")
    @PreAuthorize("@ss.hasPermission('takeout:order:query')")
    public CommonResult<List<OrderTrendItemRespVO>> getOrderTrend(
            @RequestParam(value = "merchantId", required = false) Long merchantId,
            @RequestParam(value = "days", defaultValue = "7") Integer days) {
        return success(orderService.getOrderTrend(merchantId, days));
    }

    @GetMapping("/delivery-point-stat")
    @Operation(summary = "获得近 N 日取餐点订单统计")
    @PreAuthorize("@ss.hasPermission('takeout:order:query')")
    public CommonResult<List<OrderDeliveryPointStatItemRespVO>> getOrderDeliveryPointStat(
            @RequestParam(value = "merchantId", required = false) Long merchantId,
            @RequestParam(value = "days", defaultValue = "7") Integer days) {
        return success(orderService.getOrderDeliveryPointStat(merchantId, days));
    }

    @GetMapping("/page")
    @Operation(summary = "获得订单分页")
    @PreAuthorize("@ss.hasPermission('takeout:order:query')")
    public CommonResult<PageResult<OrderRespVO>> getOrderPage(@Valid OrderPageReqVO pageReqVO) {
        PageResult<OrderDO> pageResult = orderService.getOrderPage(pageReqVO);
        List<OrderRespVO> list = pageResult.getList().stream().map(this::convertOrder).collect(Collectors.toList());
        return success(new PageResult<>(list, pageResult.getTotal()));
    }

    @GetMapping("/list-by-user")
    @Operation(summary = "获得用户的订单列表")
    @Parameter(name = "userId", description = "用户ID", required = true, example = "2048")
    @PreAuthorize("@ss.hasPermission('takeout:order:query')")
    public CommonResult<List<OrderRespVO>> getOrderListByUser(@RequestParam("userId") Long userId) {
        List<OrderDO> list = orderService.getOrderListByUserId(userId);
        return success(list.stream().map(this::convertOrder).collect(Collectors.toList()));
    }

    @GetMapping("/list-by-merchant")
    @Operation(summary = "获得商家的订单列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:order:query')")
    public CommonResult<List<OrderRespVO>> getOrderListByMerchant(@RequestParam("merchantId") Long merchantId) {
        List<OrderDO> list = orderService.getOrderListByMerchantId(merchantId);
        return success(list.stream().map(this::convertOrder).collect(Collectors.toList()));
    }

    @PutMapping("/accept")
    @Operation(summary = "商家接单")
    @Parameter(name = "id", description = "订单ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:order:update')")
    public CommonResult<Boolean> acceptOrder(@RequestParam("id") Long id) {
        orderService.acceptOrder(id);
        return success(true);
    }

    @PutMapping("/start-preparing")
    @Operation(summary = "开始制作")
    @Parameter(name = "id", description = "订单ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:order:update')")
    public CommonResult<Boolean> startPreparing(@RequestParam("id") Long id) {
        orderService.startPreparing(id);
        return success(true);
    }

    @PutMapping("/finish-preparing")
    @Operation(summary = "制作完成")
    @Parameter(name = "id", description = "订单ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:order:update')")
    public CommonResult<Boolean> finishPreparing(@RequestParam("id") Long id) {
        orderService.finishPreparing(id);
        return success(true);
    }

    @PutMapping("/confirm-delivered")
    @Operation(summary = "确认送达")
    @Parameter(name = "id", description = "订单ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:order:update')")
    public CommonResult<Boolean> confirmDelivered(@RequestParam("id") Long id) {
        orderService.confirmDelivered(id);
        return success(true);
    }

    @PutMapping("/confirm-completed")
    @Operation(summary = "确认完成")
    @Parameter(name = "id", description = "订单ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:order:update')")
    public CommonResult<Boolean> confirmCompleted(@RequestParam("id") Long id) {
        orderService.confirmCompleted(id);
        return success(true);
    }

    @PutMapping("/cancel")
    @Operation(summary = "取消订单")
    @Parameter(name = "id", description = "订单ID", required = true, example = "1024")
    @Parameter(name = "cancelReason", description = "取消原因", required = true, example = "商家取消")
    @PreAuthorize("@ss.hasPermission('takeout:order:update')")
    public CommonResult<Boolean> cancelOrder(@RequestParam("id") Long id,
                                            @RequestParam("cancelReason") String cancelReason) {
        orderService.cancelOrder(id, cancelReason);
        return success(true);
    }

    @PutMapping("/pick-up-by-pickup-code")
    @Operation(summary = "按取餐码核销订单")
    @Parameter(name = "pickupCode", description = "取餐码", required = true, example = "123456")
    @PreAuthorize("@ss.hasPermission('takeout:order:pick-up')")
    public CommonResult<Boolean> pickUpOrderByPickupCode(@RequestParam("pickupCode") String pickupCode) {
        orderService.pickUpOrderByPickupCode(pickupCode);
        return success(true);
    }

    @GetMapping("/get-by-pickup-code")
    @Operation(summary = "根据取餐码获得订单")
    @Parameter(name = "pickupCode", description = "取餐码", required = true, example = "123456")
    @PreAuthorize("@ss.hasPermission('takeout:order:query')")
    public CommonResult<OrderRespVO> getOrderByPickupCode(@RequestParam("pickupCode") String pickupCode) {
        OrderDO order = orderService.getOrderByPickupCode(pickupCode);
        return success(convertOrderDetail(order));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出订单 Excel")
    @PreAuthorize("@ss.hasPermission('takeout:order:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportOrderExcel(@Valid OrderPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<OrderDO> list = orderService.getOrderList(pageReqVO);
        List<OrderRespVO> exportList = list.stream().map(this::convertOrder).collect(Collectors.toList());
        ExcelUtils.write(response, "订单.xls", "数据", OrderRespVO.class, exportList);
    }

    private OrderRespVO convertOrderDetail(OrderDO order) {
        OrderRespVO vo = convertOrder(order);
        if (vo == null || order.getId() == null) {
            return vo;
        }
        List<OrderItemDO> items = orderService.getOrderItemList(order.getId());
        vo.setItems(items.stream().map(this::convertOrderItem).collect(Collectors.toList()));
        return vo;
    }

    private OrderItemDTO convertOrderItem(OrderItemDO item) {
        return OrderItemDTO.builder()
                .dishId(item.getDishId())
                .dishName(item.getDishName())
                .dishImage(item.getDishImg())
                .dishType(item.getProductType())
                .unitPrice(item.getPrice())
                .quantity(item.getQuantity())
                .subtotal(item.getSubtotal())
                .specification(item.getSpecification())
                .build();
    }

    private OrderRespVO convertOrder(OrderDO order) {
        if (order == null) {
            return null;
        }
        OrderRespVO vo = BeanUtils.toBean(order, OrderRespVO.class);
        vo.setStatusName(resolveStatusName(order.getStatus()));
        if (order.getDeliveryPointId() != null) {
            DeliveryPointDO point = deliveryPointService.getDeliveryPoint(order.getDeliveryPointId());
            if (point != null) {
                vo.setDeliveryPointName(point.getPointName());
            }
        }
        return vo;
    }

    private String resolveStatusName(Integer status) {
        if (status == null || status < 0 || status >= STATUS_NAMES.length) {
            return String.valueOf(status);
        }
        return STATUS_NAMES[status];
    }

}
