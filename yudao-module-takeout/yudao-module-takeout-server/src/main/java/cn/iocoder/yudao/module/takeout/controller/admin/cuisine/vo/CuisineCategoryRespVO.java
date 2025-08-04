package cn.iocoder.yudao.module.takeout.controller.admin.cuisine.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 菜系字典 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CuisineCategoryRespVO {

    @Schema(description = "菜系ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("菜系ID")
    private Long id;

    @Schema(description = "菜系名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "川菜")
    @ExcelProperty("菜系名称")
    private String name;

    @Schema(description = "图标URL", example = "https://www.iocoder.cn/icon.png")
    @ExcelProperty("图标URL")
    private String iconUrl;

    @Schema(description = "排序序号", example = "1")
    @ExcelProperty("排序序号")
    private Integer sortOrder;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("更新时间")
    private LocalDateTime updateTime;

}