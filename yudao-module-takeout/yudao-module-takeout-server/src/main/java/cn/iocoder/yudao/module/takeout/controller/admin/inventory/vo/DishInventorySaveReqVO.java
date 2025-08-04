package cn.iocoder.yudao.module.takeout.controller.admin.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 菜品库存管理新增/修改 Request VO")
@Data
public class DishInventorySaveReqVO {

    @Schema(description = "库存ID", example = "1024")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "菜品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "菜品ID不能为空")
    private Long dishId;

    @Schema(description = "取餐点ID", example = "3072")
    private Long deliveryPointId;

    @Schema(description = "库存日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2025-01-01")
    @NotNull(message = "库存日期不能为空")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate inventoryDate;

    @Schema(description = "时段分类", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "时段分类不能为空")
    private Integer timeSlot;

    @Schema(description = "总库存量", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "总库存量不能为空")
    @Min(value = 0, message = "总库存量不能为负数")
    private Integer totalStock;

    @Schema(description = "剩余库存", example = "80")
    @Min(value = 0, message = "剩余库存不能为负数")
    private Integer remainingStock;

}