package cn.iocoder.yudao.module.takeout.controller.admin.beverage.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 饮品分类字典 Response VO")
@Data
@ExcelIgnoreUnannotated
public class BeverageCategoryRespVO {

    @Schema(description = "饮品分类ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("饮品分类ID")
    private Long id;

    @Schema(description = "饮品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "可口可乐")
    @ExcelProperty("饮品名称")
    private String name;

    @Schema(description = "可选规格数组", requiredMode = Schema.RequiredMode.REQUIRED, 
            example = "[\"300ml*24 迷你瓶\", \"600ml*24\", \"1.25L*12\"]")
    @ExcelProperty("可选规格")
    private String specifications;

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