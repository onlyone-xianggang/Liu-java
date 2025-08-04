package cn.iocoder.yudao.module.takeout.controller.app.coupon.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户 App - 优惠券模板 Response VO")
@Data
public class AppCouponTemplateRespVO {

    @Schema(description = "模板ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "商家ID", example = "1")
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

    @Schema(description = "最低消费金额（分）", example = "3000")
    private Integer minAmount;

    @Schema(description = "最高优惠金额（分）", example = "1000")
    private Integer maxAmount;

    @Schema(description = "有效天数", requiredMode = Schema.RequiredMode.REQUIRED, example = "30")
    private Integer validDays;

    @Schema(description = "发行总量", requiredMode = Schema.RequiredMode.REQUIRED, example = "1000")
    private Integer totalCount;

    @Schema(description = "已领取数量", example = "156")
    private Integer receivedCount;

    @Schema(description = "已使用数量", example = "89")
    private Integer usedCount;

    @Schema(description = "剩余数量", example = "844")
    private Integer remainingCount;

    @Schema(description = "开始时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime startTime;

    @Schema(description = "结束时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime endTime;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "状态名称", example = "进行中")
    private String statusName;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "是否可领取", example = "true")
    private Boolean canReceive;

    @Schema(description = "优惠描述", example = "立减¥5")
    private String discountDesc;

    // ========== 扩展方法 ==========

    public Integer getRemainingCount() {
        if (remainingCount != null) {
            return remainingCount;
        }
        return totalCount != null && receivedCount != null ? 
                totalCount - receivedCount : 0;
    }

    public String getTypeName() {
        if (typeName != null) {
            return typeName;
        }
        if (type != null) {
            return switch (type) {
                case 1 -> "折扣券";
                case 2 -> "现金券";
                case 3 -> "礼品券";
                default -> "未知";
            };
        }
        return "未知";
    }

    public String getStatusName() {
        if (statusName != null) {
            return statusName;
        }
        if (status != null) {
            return switch (status) {
                case 0 -> "未开始";
                case 1 -> "进行中";
                case 2 -> "已结束";
                default -> "未知";
            };
        }
        return "未知";
    }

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

    public Boolean getCanReceive() {
        if (canReceive != null) {
            return canReceive;
        }
        return status != null && status == 1 && 
               totalCount != null && receivedCount != null && 
               totalCount > receivedCount;
    }

}