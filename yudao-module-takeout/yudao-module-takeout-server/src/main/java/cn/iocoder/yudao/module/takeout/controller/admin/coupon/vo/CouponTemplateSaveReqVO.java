package cn.iocoder.yudao.module.takeout.controller.admin.coupon.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 优惠券模板新增/修改 Request VO")
@Data
public class CouponTemplateSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "名称不能为空")
    private String name;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "类型 1折扣/2满减/3礼品", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "类型不能为空")
    private Integer type;

    @Schema(description = "面值/折扣值", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "面值不能为空")
    private Integer value;

    @Schema(description = "最低消费（分）")
    private Integer minAmount;

    @Schema(description = "最高优惠（分）")
    private Integer maxAmount;

    @Schema(description = "有效天数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "有效天数不能为空")
    private Integer validDays;

    @Schema(description = "发放总量", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "发放总量不能为空")
    private Integer totalCount;

    @Schema(description = "每人限领")
    private Integer maxReceiveCount;

    @Schema(description = "适用范围")
    private Integer applicableScope;

    @Schema(description = "开始时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @Schema(description = "结束时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    @Schema(description = "状态 0禁用/1启用")
    private Integer status;

}
