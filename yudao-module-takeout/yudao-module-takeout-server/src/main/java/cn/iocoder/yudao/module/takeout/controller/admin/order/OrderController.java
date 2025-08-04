package cn.iocoder.yudao.module.takeout.controller.admin.order;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.order.vo.OrderRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderDO;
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

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 外卖订单")
@RestController
@RequestMapping("/takeout/order")
@Validated
@Slf4j
public class OrderController {

    @Resource
    private OrderService orderService;

    @GetMapping("/get")
    @Operation(summary = "获得订单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:order:query')")
    public CommonResult<OrderRespVO> getOrder(@RequestParam("id") Long id) {
        OrderDO order = orderService.getOrder(id);
        return success(BeanUtils.toBean(order, OrderRespVO.class));
    }

    @GetMapping("/get-by-no")
    @Operation(summary = "根据订单号获得订单")
    @Parameter(name = "orderNo", description = "订单号", required = true, example = "T202501010001")
    @PreAuthorize("@ss.hasPermission('takeout:order:query')")
    public CommonResult<OrderRespVO> getOrderByOrderNo(@RequestParam("orderNo") String orderNo) {
        OrderDO order = orderService.getOrderByOrderNo(orderNo);
        return success(BeanUtils.toBean(order, OrderRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得订单分页")
    @PreAuthorize("@ss.hasPermission('takeout:order:query')")
    public CommonResult<PageResult<OrderRespVO>> getOrderPage(@Valid OrderPageReqVO pageReqVO) {
        PageResult<OrderDO> pageResult = orderService.getOrderPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, OrderRespVO.class));
    }

    @GetMapping("/list-by-user")
    @Operation(summary = "获得用户的订单列表")
    @Parameter(name = "userId", description = "用户ID", required = true, example = "2048")
    @PreAuthorize("@ss.hasPermission('takeout:order:query')")
    public CommonResult<List<OrderRespVO>> getOrderListByUser(@RequestParam("userId") Long userId) {
        List<OrderDO> list = orderService.getOrderListByUserId(userId);
        return success(BeanUtils.toBean(list, OrderRespVO.class));
    }

    @GetMapping("/list-by-merchant")
    @Operation(summary = "获得商家的订单列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:order:query')")
    public CommonResult<List<OrderRespVO>> getOrderListByMerchant(@RequestParam("merchantId") Long merchantId) {
        List<OrderDO> list = orderService.getOrderListByMerchantId(merchantId);
        return success(BeanUtils.toBean(list, OrderRespVO.class));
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

    @GetMapping("/export-excel")
    @Operation(summary = "导出订单 Excel")
    @PreAuthorize("@ss.hasPermission('takeout:order:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportOrderExcel(@Valid OrderPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<OrderDO> list = orderService.getOrderList(pageReqVO);
        // 导出 Excel
        ExcelUtils.write(response, "订单.xls", "数据", OrderRespVO.class,
                        BeanUtils.toBean(list, OrderRespVO.class));
    }

}