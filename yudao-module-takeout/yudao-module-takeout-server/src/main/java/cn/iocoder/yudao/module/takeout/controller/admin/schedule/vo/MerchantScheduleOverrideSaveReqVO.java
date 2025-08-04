package cn.iocoder.yudao.module.takeout.controller.admin.schedule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 商家特殊日期时间规则覆盖新增/修改 Request VO")
@Data
public class MerchantScheduleOverrideSaveReqVO {

    @Schema(description = "规则ID", example = "29672")
    private Long id;

    @Schema(description = "关联商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16263")
    @NotNull(message = "关联商家ID不能为空")
    private Long merchantId;

    @Schema(description = "特殊日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2023-12-01")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    @NotNull(message = "特殊日期不能为空")
    private LocalDate ruleDate;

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