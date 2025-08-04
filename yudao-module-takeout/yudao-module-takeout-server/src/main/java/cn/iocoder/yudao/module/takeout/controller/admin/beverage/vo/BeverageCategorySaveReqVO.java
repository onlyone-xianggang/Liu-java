package cn.iocoder.yudao.module.takeout.controller.admin.beverage.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - 饮品分类字典新增/修改 Request VO")
@Data
public class BeverageCategorySaveReqVO {

    @Schema(description = "饮品分类ID", example = "1024")
    private Long id;

    @Schema(description = "饮品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "可口可乐")
    @NotEmpty(message = "饮品名称不能为空")
    private String name;

    @Schema(description = "可选规格数组", requiredMode = Schema.RequiredMode.REQUIRED, 
            example = "[\"300ml*24 迷你瓶\", \"600ml*24\", \"1.25L*12\"]")
    @NotEmpty(message = "可选规格不能为空")
    private String specifications;

    @Schema(description = "排序序号", example = "1")
    private Integer sortOrder;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

}