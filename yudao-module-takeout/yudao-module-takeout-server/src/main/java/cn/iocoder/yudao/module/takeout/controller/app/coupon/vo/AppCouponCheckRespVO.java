package cn.iocoder.yudao.module.takeout.controller.app.coupon.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 优惠券检查结果 Response VO")
@Data
public class AppCouponCheckRespVO {

    @Schema(description = "优惠券ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long couponId;

    @Schema(description = "是否可用", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean usable;

    @Schema(description = "检查结果消息", requiredMode = Schema.RequiredMode.REQUIRED, example = "可以使用")
    private String message;

    @Schema(description = "优惠金额（分）", example = "500")
    private Integer discountAmount;

    @Schema(description = "优惠后金额（分）", example = "4500")
    private Integer finalAmount;

}