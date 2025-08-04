package cn.iocoder.yudao.module.takeout.controller.app.category.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 菜系分类 Response VO")
@Data
public class AppCuisineCategoryRespVO {

    @Schema(description = "菜系ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "菜系名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "川菜")
    private String name;

    @Schema(description = "图标URL", example = "https://www.iocoder.cn/icon/sichuan.png")
    private String iconUrl;

    @Schema(description = "排序序号", example = "1")
    private Integer sortOrder;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "商家数量", example = "15")
    private Integer merchantCount;

    @Schema(description = "菜品数量", example = "128")
    private Integer dishCount;

}