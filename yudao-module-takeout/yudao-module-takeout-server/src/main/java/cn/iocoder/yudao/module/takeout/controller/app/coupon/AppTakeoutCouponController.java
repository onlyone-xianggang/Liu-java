package cn.iocoder.yudao.module.takeout.controller.app.coupon;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.app.coupon.vo.*;
import cn.iocoder.yudao.module.takeout.service.coupon.TakeoutCouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.COUPON_RECEIVE_ONLY_LOTTERY;

@Tag(name = "用户 App - 外卖优惠券")
@RestController
@RequestMapping("/takeout/coupon")
@Validated
@Slf4j
public class AppTakeoutCouponController {

    @Resource
    private TakeoutCouponService takeoutCouponService;

    @GetMapping("/template/page")
    @Operation(summary = "获得优惠券模板分页")
    @PermitAll
    public CommonResult<PageResult<AppCouponTemplateRespVO>> getCouponTemplatePage(@Valid AppCouponTemplatePageReqVO pageReqVO) {
        return success(takeoutCouponService.getTemplatePage(pageReqVO));
    }

    @PostMapping("/template/receive")
    @Operation(summary = "领取优惠券（已关闭：仅抽奖可获得）")
    @Parameter(name = "templateId", description = "优惠券模板ID", required = true, example = "1024")
    @Deprecated
    public CommonResult<Boolean> receiveCoupon(@RequestParam("templateId") Long templateId) {
        // 顾客主动领券已关闭；券仅能通过抽奖中奖发放（内部仍调 TakeoutCouponService#receiveCoupon）
        throw exception(COUPON_RECEIVE_ONLY_LOTTERY);
    }

    @GetMapping("/my/page")
    @Operation(summary = "获得我的优惠券分页")
    public CommonResult<PageResult<AppUserCouponRespVO>> getMyCouponPage(@Valid AppUserCouponPageReqVO pageReqVO) {
        return success(takeoutCouponService.getMyCouponPage(getLoginUserId(), pageReqVO));
    }

    @GetMapping("/my/valid")
    @Operation(summary = "现有优惠券（未使用且未过期）")
    public CommonResult<PageResult<AppUserCouponRespVO>> getMyValidCoupons(@Valid AppUserCouponPageReqVO pageReqVO) {
        return success(takeoutCouponService.getMyValidCoupons(getLoginUserId(), pageReqVO));
    }

    @GetMapping("/my/invalid")
    @Operation(summary = "已使用/已过期优惠券（过期或使用后保留30天）")
    public CommonResult<PageResult<AppUserCouponRespVO>> getMyInvalidCoupons(@Valid AppUserCouponPageReqVO pageReqVO) {
        return success(takeoutCouponService.getMyInvalidCoupons(getLoginUserId(), pageReqVO));
    }

    @GetMapping("/my/available")
    @Operation(summary = "获得可用优惠券列表")
    @Parameter(name = "merchantId", description = "商家ID", example = "1024")
    @Parameter(name = "amount", description = "订单金额（分）", example = "5000")
    public CommonResult<List<AppUserCouponRespVO>> getAvailableCoupons(
            @RequestParam(value = "merchantId", required = false) Long merchantId,
            @RequestParam(value = "amount", required = false) Integer amount) {
        return success(takeoutCouponService.getAvailableCoupons(getLoginUserId(), merchantId, amount));
    }

    @GetMapping("/my/count")
    @Operation(summary = "获得我的优惠券数量统计")
    public CommonResult<Map<String, Long>> getMyCouponCount() {
        return success(takeoutCouponService.getMyCouponCount(getLoginUserId()));
    }

    @GetMapping("/check-usable")
    @Operation(summary = "检查优惠券是否可用")
    @Parameter(name = "couponId", description = "用户优惠券ID", required = true, example = "1024")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1")
    @Parameter(name = "amount", description = "订单金额（分）", required = true, example = "5000")
    public CommonResult<AppCouponCheckRespVO> checkCouponUsable(
            @RequestParam("couponId") Long couponId,
            @RequestParam("merchantId") Long merchantId,
            @RequestParam("amount") Integer amount) {
        return success(takeoutCouponService.checkCouponUsable(getLoginUserId(), couponId, merchantId, amount));
    }

}
