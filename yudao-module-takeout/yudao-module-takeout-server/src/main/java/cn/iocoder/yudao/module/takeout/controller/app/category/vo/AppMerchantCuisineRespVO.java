package cn.iocoder.yudao.module.takeout.controller.app.category.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 商家菜系 Response VO")
@Data
public class AppMerchantCuisineRespVO {

    @Schema(description = "关联ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long merchantId;

    @Schema(description = "菜系ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long cuisineId;

    @Schema(description = "菜系名称", example = "川菜")
    private String cuisineName;

    @Schema(description = "商家自定义菜系名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "正宗川菜")
    private String name;

    @Schema(description = "封面图片URL", example = "https://www.iocoder.cn/cuisine-cover.jpg")
    private String coverImage;

    @Schema(description = "排序序号", example = "1")
    private Integer sortOrder;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "菜品数量", example = "25")
    private Integer dishCount;

    @Schema(description = "推荐菜品数量", example = "8")
    private Integer recommendedDishCount;

    @Schema(description = "平均价格（分）", example = "2800")
    private Integer averagePrice;

    @Schema(description = "价格范围", example = "¥15 - ¥60")
    private String priceRange;

}