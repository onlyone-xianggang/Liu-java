package cn.iocoder.yudao.module.takeout.controller.admin.coupon;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.coupon.vo.CouponTemplatePageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.coupon.vo.CouponTemplateRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.coupon.vo.CouponTemplateSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.coupon.CouponTemplateDO;
import cn.iocoder.yudao.module.takeout.service.coupon.CouponTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 优惠券模板")
@RestController
@RequestMapping("/takeout/coupon-template")
@Validated
public class CouponTemplateController {

    @Resource
    private CouponTemplateService couponTemplateService;

    @PostMapping("/create")
    @Operation(summary = "创建优惠券模板")
    @PreAuthorize("@ss.hasPermission('takeout:coupon-template:create')")
    public CommonResult<Long> createCouponTemplate(@Valid @RequestBody CouponTemplateSaveReqVO createReqVO) {
        return success(couponTemplateService.createCouponTemplate(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新优惠券模板")
    @PreAuthorize("@ss.hasPermission('takeout:coupon-template:update')")
    public CommonResult<Boolean> updateCouponTemplate(@Valid @RequestBody CouponTemplateSaveReqVO updateReqVO) {
        couponTemplateService.updateCouponTemplate(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除优惠券模板")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('takeout:coupon-template:delete')")
    public CommonResult<Boolean> deleteCouponTemplate(@RequestParam("id") Long id) {
        couponTemplateService.deleteCouponTemplate(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得优惠券模板")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('takeout:coupon-template:query')")
    public CommonResult<CouponTemplateRespVO> getCouponTemplate(@RequestParam("id") Long id) {
        CouponTemplateDO template = couponTemplateService.getCouponTemplate(id);
        return success(BeanUtils.toBean(template, CouponTemplateRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得优惠券模板分页")
    @PreAuthorize("@ss.hasPermission('takeout:coupon-template:query')")
    public CommonResult<PageResult<CouponTemplateRespVO>> getCouponTemplatePage(@Valid CouponTemplatePageReqVO pageReqVO) {
        PageResult<CouponTemplateDO> pageResult = couponTemplateService.getCouponTemplatePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CouponTemplateRespVO.class));
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新优惠券模板状态")
    @PreAuthorize("@ss.hasPermission('takeout:coupon-template:update')")
    public CommonResult<Boolean> updateCouponTemplateStatus(@RequestParam("id") Long id,
                                                            @RequestParam("status") Integer status) {
        couponTemplateService.updateCouponTemplateStatus(id, status);
        return success(true);
    }

}
