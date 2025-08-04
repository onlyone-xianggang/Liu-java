package cn.iocoder.yudao.module.takeout.controller.admin.cuisine.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - 菜系字典新增/修改 Request VO")
@Data
public class CuisineCategorySaveReqVO {

    @Schema(description = "菜系ID", example = "1024")
    private Long id;

    @Schema(description = "菜系名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "川菜")
    @NotEmpty(message = "菜系名称不能为空")
    private String name;

    @Schema(description = "图标URL", example = "https://www.iocoder.cn/icon.png")
    private String iconUrl;

    @Schema(description = "排序序号", example = "1")
    private Integer sortOrder;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

}