package cn.iocoder.yudao.module.takeout.controller.admin.schedule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;

@Schema(description = "管理后台 - 商家接单时间规则新增/修改 Request VO")
@Data
public class MerchantScheduleSaveReqVO {

    @Schema(description = "规则ID", example = "29672")
    private Long id;

    @Schema(description = "关联商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16263")
    @NotNull(message = "关联商家ID不能为空")
    private Long merchantId;

    @Schema(description = "餐段类型（1午餐/2晚餐）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "餐段类型不能为空")
    private Integer mealType;

    @Schema(description = "提前预订天数", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "提前预订天数不能为空")
    private Integer orderBeforeDays;

    @Schema(description = "开始接单时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "开始接单时间不能为空")
    private LocalTime startTime;

    @Schema(description = "截止接单时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "截止接单时间不能为空")
    private LocalTime endTime;

    @Schema(description = "出餐开始时间")
    private LocalTime openHours;

    @Schema(description = "最大接单量", example = "100")
    private Integer maxOrders;

    @Schema(description = "状态（0禁用/1启用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

}