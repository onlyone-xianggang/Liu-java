package cn.iocoder.yudao.module.takeout.controller.app.apply;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.takeout.controller.app.apply.vo.AppDeliveryLocationApplyCreateReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.apply.vo.AppOrderDamageClaimCreateReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.apply.DeliveryLocationApplyDO;
import cn.iocoder.yudao.module.takeout.service.apply.TakeoutApplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 配餐/餐损申请")
@RestController
@RequestMapping("/takeout/apply")
@Validated
public class AppTakeoutApplyController {

    @Resource
    private TakeoutApplyService takeoutApplyService;

    @PostMapping("/delivery-location/create")
    @Operation(summary = "用户申请临时配餐地点")
    public CommonResult<Long> createDeliveryLocationApply(@Valid @RequestBody AppDeliveryLocationApplyCreateReqVO reqVO) {
        return success(takeoutApplyService.createDeliveryLocationApply(getLoginUserId(), reqVO));
    }

    @GetMapping("/delivery-location/my-list")
    @Operation(summary = "我的配餐地点申请")
    public CommonResult<List<DeliveryLocationApplyDO>> myDeliveryLocationApplies() {
        return success(takeoutApplyService.getMyDeliveryLocationApplies(getLoginUserId()));
    }

    @GetMapping("/delivery-location/list")
    @Operation(summary = "店主查看配餐地点申请")
    public CommonResult<List<DeliveryLocationApplyDO>> listDeliveryLocationApplies(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(takeoutApplyService.getDeliveryLocationAppliesForOwner(getLoginUserId(), merchantId, status));
    }

    @PutMapping("/delivery-location/audit")
    @Operation(summary = "店主审核配餐地点申请")
    public CommonResult<Boolean> auditDeliveryLocationApply(
            @RequestParam("id") Long id,
            @RequestParam("status") Integer status,
            @RequestParam(value = "auditRemark", required = false) String auditRemark) {
        takeoutApplyService.auditDeliveryLocationApply(getLoginUserId(), id, status, auditRemark);
        return success(true);
    }

    @PostMapping("/damage-claim/create")
    @Operation(summary = "用户提交餐损赔付申请")
    public CommonResult<Long> createDamageClaim(@Valid @RequestBody AppOrderDamageClaimCreateReqVO reqVO) {
        return success(takeoutApplyService.createDamageClaim(getLoginUserId(), reqVO));
    }

    @PutMapping("/damage-claim/audit")
    @Operation(summary = "店主审核餐损赔付")
    public CommonResult<Boolean> auditDamageClaim(
            @RequestParam("id") Long id,
            @RequestParam("status") Integer status,
            @RequestParam(value = "auditRemark", required = false) String auditRemark) {
        takeoutApplyService.auditDamageClaim(getLoginUserId(), id, status, auditRemark);
        return success(true);
    }

}
