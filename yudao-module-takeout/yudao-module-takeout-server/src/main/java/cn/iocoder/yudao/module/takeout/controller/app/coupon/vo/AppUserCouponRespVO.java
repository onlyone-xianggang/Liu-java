package cn.iocoder.yudao.module.takeout.controller.app.coupon.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "用户 App - 我的优惠券 Response VO")
@Data
public class AppUserCouponRespVO {

    @Schema(description = "用户券ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    private Long userId;

    @Schema(description = "模板ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long templateId;

    @Schema(description = "商家ID", example = "1024")
    private Long merchantId;

    @Schema(description = "商家名称", example = "川味餐厅")
    private String merchantName;

    @Schema(description = "优惠券名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "新用户立减5元")
    private String name;

    @Schema(description = "优惠券描述", example = "新用户专享，满30元可用")
    private String description;

    @Schema(description = "优惠券类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer type;

    @Schema(description = "类型名称", example = "现金券")
    private String typeName;

    @Schema(description = "面值（分/折扣率*100）", requiredMode = Schema.RequiredMode.REQUIRED, example = "500")
    private Integer value;

    @Schema(description = "使用条件（分）", example = "3000")
    private Integer minAmount;

    @Schema(description = "最高优惠金额（分）", example = "1000")
    private Integer maxAmount;

    @Schema(description = "使用状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "状态名称", example = "未使用")
    private String statusName;

    @Schema(description = "有效期开始", requiredMode = Schema.RequiredMode.REQUIRED, example = "2025-01-15")
    private LocalDate startDate;

    @Schema(description = "有效期截止", requiredMode = Schema.RequiredMode.REQUIRED, example = "2025-02-15")
    private LocalDate expireDate;

    @Schema(description = "使用时间")
    private LocalDateTime usedTime;

    @Schema(description = "使用的订单ID", example = "2048")
    private Long usedOrderId;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "剩余天数", example = "15")
    private Integer daysLeft;

    @Schema(description = "优惠描述", example = "立减¥5")
    private String discountDesc;

    @Schema(description = "使用条件描述", example = "满¥30可用")
    private String conditionDesc;

    @Schema(description = "是否即将过期", example = "false")
    private Boolean nearExpiry;

    @Schema(description = "抽奖奖项类型：CASH/COUPON/GIFT", example = "CASH")
    private String prizeType;

    @Schema(description = "奖项展示文案（对应转盘 label）", example = "12元现金卷")
    private String text;

    @Schema(description = "抵扣参数：CASH=元；COUPON=折扣系数如0.95；GIFT=空", example = "12")
    private Double deduct;

    @Schema(description = "中奖/发卡时间")
    private LocalDateTime winAPrizeDate;

    @Schema(description = "是否过期：0否 1是", example = "0")
    private Integer isItExpired;

    @Schema(description = "使用说明 tips", example = "付款时可抵扣12元现金")
    private String tips;

    // ========== 扩展方法 ==========

    public String getDiscountDesc() {
        if (discountDesc != null) {
            return discountDesc;
        }
        if (type != null && value != null) {
            return switch (type) {
                case 1 -> String.format("%.1f折", value / 10.0);
                case 2 -> String.format("立减¥%.2f", value / 100.0);
                case 3 -> "礼品券";
                default -> "优惠券";
            };
        }
        return "优惠券";
    }

    public String getConditionDesc() {
        if (conditionDesc != null) {
            return conditionDesc;
        }
        if (minAmount != null && minAmount > 0) {
            return String.format("满¥%.2f可用", minAmount / 100.0);
        }
        return "无门槛";
    }

    public Boolean getNearExpiry() {
        if (nearExpiry != null) {
            return nearExpiry;
        }
        return daysLeft != null && daysLeft > 0 && daysLeft <= 3;
    }

}