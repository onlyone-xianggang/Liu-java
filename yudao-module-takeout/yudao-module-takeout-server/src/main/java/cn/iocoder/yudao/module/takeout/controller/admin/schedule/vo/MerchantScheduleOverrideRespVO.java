package cn.iocoder.yudao.module.takeout.controller.admin.schedule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Schema(description = "管理后台 - 商家特殊日期时间规则覆盖 Response VO")
@Data
public class MerchantScheduleOverrideRespVO {

    @Schema(description = "规则ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "29672")
    private Long id;

    @Schema(description = "关联商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16263")
    private Long merchantId;

    @Schema(description = "特殊日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2023-12-01")
    private LocalDate ruleDate;

    @Schema(description = "餐段类型（1午餐/2晚餐）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer mealType;

    @Schema(description = "提前预订天数", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer orderBeforeDays;

    @Schema(description = "开始接单时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalTime startTime;

    @Schema(description = "截止接单时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalTime endTime;

    @Schema(description = "出餐开始时间")
    private LocalTime openHours;

    @Schema(description = "最大接单量", example = "100")
    private Integer maxOrders;

    @Schema(description = "状态（0禁用/1启用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}