package cn.iocoder.yudao.module.takeout.controller.app.dish.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "用户 App - 菜品信息 Response VO")
@Data
public class AppDishRespVO {

    @Schema(description = "菜品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long merchantId;

    @Schema(description = "所属商家菜系ID", example = "1")
    private Long merchantCuisineId;

    @Schema(description = "所属菜系名称（店主上传的展示名）", example = "川菜")
    private String cuisineName;

    @Schema(description = "产品类型（1菜品/2饮品）", example = "1")
    private Integer productType;

    @Schema(description = "所属餐盒ID", example = "12")
    private Long lunchBoxId;

    @Schema(description = "菜品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "宫保鸡丁")
    private String name;

    @Schema(description = "封面图片", example = "https://www.iocoder.cn/dish.jpg")
    private List<String> coverImage;

    @Schema(description = "菜品描述", example = "经典川菜，香辣下饭")
    private String description;

    @Schema(description = "一格价格（分）", example = "800")
    private Integer framePrice;

    @Schema(description = "小份价格（分）", example = "1800")
    private Integer smallPortionPrice;

    @Schema(description = "标准价格（分）", example = "2800")
    private Integer standardPrice;

    @Schema(description = "饮品价格（分）", example = "500")
    private Integer beveragePrice;

    @Schema(description = "饮品规格", example = "500ml")
    private String beverageSpecification;

    @Schema(description = "折扣价（分）", example = "2500")
    private Integer discountPrice;

    @Schema(description = "每百克热量值", example = "285")
    private Integer heatPer100g;

    @Schema(description = "荤素（0素菜/1荤菜）", example = "1")
    private Integer isH;

    @Schema(description = "是否推荐（0否/1是）", example = "0")
    private Integer isRecommend;

    @Schema(description = "是否精选（0否/1是）", example = "0")
    private Integer isSelected;

    @Schema(description = "温馨提示", example = "微辣，适合大众口味")
    private String tips;

    @Schema(description = "销售时段", requiredMode = Schema.RequiredMode.REQUIRED, example = "3")
    private Integer salesCycle;

    @Schema(description = "累计销量", example = "1288")
    private Integer cumulativeSales;

    @Schema(description = "月销售量", example = "128")
    private Integer monthlySales;

    @Schema(description = "菜品分类", example = "2")
    private Integer category;

    @Schema(description = "平均评分", example = "4.5")
    private BigDecimal rating;

    @Schema(description = "评分次数", example = "256")
    private Integer ratingCount;

    @Schema(description = "是否有库存", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean inStock;

}