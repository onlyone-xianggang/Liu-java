package cn.iocoder.yudao.module.takeout.controller.admin.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 菜品库存管理 Response VO")
@Data
@ExcelIgnoreUnannotated
public class DishInventoryRespVO {

    @Schema(description = "库存ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("库存ID")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("商家ID")
    private Long merchantId;

    @Schema(description = "菜品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @ExcelProperty("菜品ID")
    private Long dishId;

    @Schema(description = "取餐点ID", example = "3072")
    @ExcelProperty("取餐点ID")
    private Long deliveryPointId;

    @Schema(description = "库存日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2025-01-01")
    @ExcelProperty("库存日期")
    private LocalDate inventoryDate;

    @Schema(description = "时段分类", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("时段分类")
    private Integer timeSlot;

    @Schema(description = "总库存量", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @ExcelProperty("总库存量")
    private Integer totalStock;

    @Schema(description = "剩余库存", requiredMode = Schema.RequiredMode.REQUIRED, example = "80")
    @ExcelProperty("剩余库存")
    private Integer remainingStock;

    @Schema(description = "乐观锁版本", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("版本号")
    private Integer version;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("更新时间")
    private LocalDateTime updateTime;

    // ========== 扩展字段 ==========

    @Schema(description = "菜品名称", example = "宫保鸡丁")
    @ExcelProperty("菜品名称")
    private String dishName;

    @Schema(description = "商家名称", example = "川味餐厅")
    @ExcelProperty("商家名称")
    private String merchantName;

    @Schema(description = "取餐点名称", example = "总部大楼")
    @ExcelProperty("取餐点名称")
    private String deliveryPointName;

    @Schema(description = "库存状态", example = "正常")
    @ExcelProperty("库存状态")
    private String stockStatus;

    @Schema(description = "库存使用率", example = "20%")
    @ExcelProperty("库存使用率")
    private String stockUsageRate;

}