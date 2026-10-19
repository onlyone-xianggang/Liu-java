package cn.iocoder.yudao.module.takeout.controller.app.dish.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "用户 App - 菜品详情 Response VO")
@Data
public class AppDishDetailRespVO {

    @Schema(description = "菜品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long merchantId;

    @Schema(description = "商家菜系ID", example = "1")
    private Long merchantCuisineId;

    @Schema(description = "所属菜系名称（店主上传的展示名）", example = "川菜")
    private String cuisineName;

    @Schema(description = "饮品分类ID", example = "1")
    private Long beverageCategoryId;

    @Schema(description = "菜品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "宫保鸡丁")
    private String name;

    @Schema(description = "封面图片", example = "https://www.iocoder.cn/dish.jpg")
    private String coverImage;

    @Schema(description = "封面图片数组", example = "https://www.iocoder.cn/dish.jpg")
    private String coverImages;

    @Schema(description = "菜品描述", example = "经典川菜，香辣下饭，选用优质鸡胸肉...")
    private String description;

    // ========== 价格体系 ==========

    @Schema(description = "一格价格（分）", example = "800")
    private Integer framePrice;

    @Schema(description = "一格材料用量（克）", example = "120")
    private Integer framePortion;

    @Schema(description = "小份价格（分）", example = "1800")
    private Integer smallPortionPrice;

    @Schema(description = "小份材料用量（克）", example = "280")
    private Integer smallPortion;

    @Schema(description = "标准价格（分）", example = "2800")
    private Integer standardPrice;

    @Schema(description = "标准份材料用量（克）", example = "400")
    private Integer standardPortion;

    @Schema(description = "饮品价格（分）", example = "500")
    private Integer beveragePrice;

    @Schema(description = "饮品规格", example = "500ml")
    private String beverageSpecification;

    @Schema(description = "折扣价（分）", example = "2500")
    private Integer discountPrice;

    // ========== 营养和提示信息 ==========

    @Schema(description = "每百克热量值", example = "285")
    private Integer heatPer100g;

    @Schema(description = "温馨提示", example = "微辣，适合大众口味；含有花生，过敏者慎用")
    private String tips;

    // ========== 销售信息 ==========

    @Schema(description = "销售时段", requiredMode = Schema.RequiredMode.REQUIRED, example = "3")
    private Integer salesCycle;

    @Schema(description = "日库存量", example = "50")
    private Integer dailyStock;

    @Schema(description = "累计销量", example = "1288")
    private Integer cumulativeSales;

    @Schema(description = "月销售量", example = "128")
    private Integer monthlySales;

    @Schema(description = "菜品分类", example = "2")
    private Integer category;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    // ========== 评价信息 ==========

    @Schema(description = "平均评分", example = "4.5")
    private BigDecimal rating;

    @Schema(description = "评分次数", example = "256")
    private Integer ratingCount;

    @Schema(description = "最近评分时间")
    private LocalDateTime lastRatedAt;

    // ========== 库存信息 ==========

    @Schema(description = "总库存", example = "100")
    private Integer totalStock;

    @Schema(description = "剩余库存", example = "68")
    private Integer remainingStock;

    @Schema(description = "是否有库存", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean inStock;

    // ========== 时间信息 ==========

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime updateTime;

}