package cn.iocoder.yudao.module.takeout.controller.app.staff;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.takeout.controller.app.staff.vo.AppStaffMealTicketRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.staff.vo.AppStaffOrderRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.staff.vo.AppStaffProcurementStatRespVO;
import cn.iocoder.yudao.module.takeout.service.staff.TakeoutStaffService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 店主/配送员工作台")
@RestController
@RequestMapping("/takeout/staff")
@Validated
public class AppTakeoutStaffController {

    @Resource
    private TakeoutStaffService takeoutStaffService;

    @GetMapping("/order/list")
    @Operation(summary = "员工查看订单列表（店主/配送员）")
    public CommonResult<List<AppStaffOrderRespVO>> getOrderList(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(takeoutStaffService.getStaffOrderList(getLoginUserId(), merchantId, status));
    }

    @PutMapping("/order/release-meal")
    @Operation(summary = "店长出餐（待出餐→配送中）")
  public CommonResult<Boolean> releaseMeal(@RequestParam("orderId") Long orderId) {
        takeoutStaffService.releaseMeal(getLoginUserId(), orderId);
        return success(true);
    }

    @PutMapping("/order/mark-delivered")
    @Operation(summary = "配送员确认送达（配送中→已送达）")
    public CommonResult<Boolean> markDelivered(@RequestParam("orderId") Long orderId) {
        takeoutStaffService.markDelivered(getLoginUserId(), orderId);
        return success(true);
    }

    @PutMapping("/order/mark-delivered-by-code")
    @Operation(summary = "配送员按取餐码确认送达")
    public CommonResult<Boolean> markDeliveredByCode(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam("pickupCode") String pickupCode) {
        takeoutStaffService.markDeliveredByPickupCode(getLoginUserId(), merchantId, pickupCode);
        return success(true);
    }

    @GetMapping("/order/get-by-pickup-code")
    @Operation(summary = "按取餐码查询订单（员工）")
    public CommonResult<AppStaffOrderRespVO> getByPickupCode(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam("pickupCode") String pickupCode) {
        return success(takeoutStaffService.getOrderByPickupCode(getLoginUserId(), merchantId, pickupCode));
    }

    @GetMapping("/meal-tickets")
    @Operation(summary = "出餐票据（按套餐/菜系排序，店主）")
    public CommonResult<List<AppStaffMealTicketRespVO>> getMealTickets(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam("expectedDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate expectedDate,
            @RequestParam(value = "mealType", required = false) Integer mealType) {
        return success(takeoutStaffService.getMealTickets(getLoginUserId(), merchantId, expectedDate, mealType));
    }

    @GetMapping("/procurement-stats")
    @Operation(summary = "采购分量统计（店主）")
    public CommonResult<AppStaffProcurementStatRespVO> getProcurementStats(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam("expectedDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate expectedDate,
            @RequestParam(value = "mealType", required = false) Integer mealType) {
        return success(takeoutStaffService.getProcurementStats(getLoginUserId(), merchantId, expectedDate, mealType));
    }

}
