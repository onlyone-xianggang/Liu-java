package cn.iocoder.yudao.module.takeout.controller.app.category.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "用户 App - 饮品分类 Response VO")
@Data
public class AppBeverageCategoryRespVO {

    @Schema(description = "饮品分类ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "饮品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "可口可乐")
    private String name;

    @Schema(description = "可选规格数组", example = "[\"300ml*24\", \"500ml*24\"]")
    private String specifications;

    @Schema(description = "规格列表")
    private List<String> specificationList;

    @Schema(description = "规格数量", example = "6")
    private Integer specificationCount;

    @Schema(description = "排序序号", example = "1")
    private Integer sortOrder;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "品牌图标", example = "https://www.iocoder.cn/icon/coca-cola.png")
    private String brandIcon;

    @Schema(description = "价格范围", example = "¥2.5 - ¥15.0")
    private String priceRange;

}