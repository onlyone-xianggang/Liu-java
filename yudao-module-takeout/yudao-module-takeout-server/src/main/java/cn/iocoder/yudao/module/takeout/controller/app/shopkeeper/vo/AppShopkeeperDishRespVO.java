package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 店主菜品信息 Response VO
 *
 * @author 芋道源码
 */
@Schema(description = "用户 App - 店主菜品信息 Response VO")
@Data
public class AppShopkeeperDishRespVO {

    @Schema(description = "菜品ID", example = "1")
    private Long id;

    @Schema(description = "商家ID", example = "1")
    private Long merchantId;

    @Schema(description = "菜品名称", example = "宫保鸡丁")
    private String name;

    @Schema(description = "商家菜系ID", example = "1")
    private Long merchantCuisineId;

    @Schema(description = "所属菜系名称（店主上传的展示名）", example = "川菜")
    private String cuisineName;

    @Schema(description = "产品类型（1菜品/2饮品）", example = "1")
    private Integer productType;

    @Schema(description = "所属餐盒ID", example = "12")
    private Long lunchBoxId;

    @Schema(description = "饮品分类ID", example = "1")
    private Long beverageCategoryId;

    @Schema(description = "菜品描述", example = "经典川菜，香辣可口")
    private String description;

    @Schema(description = "封面图片URL列表", example = "[\"https://example.com/dish1.jpg\", \"https://example.com/dish2.jpg\"]")
    private List<String> coverImages;

    // ========== 菜品价格体系（仅菜品使用，单位：分） ==========
    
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

    // ========== 饮品价格体系（仅饮品使用，单位：分） ==========

    @Schema(description = "饮品价格（分）", example = "500")
    private Integer beveragePrice;

    @Schema(description = "饮品规格", example = "500ml")
    private String beverageSpecification;

    @Schema(description = "折扣价（分）", example = "2500")
    private Integer discountPrice;

    @Schema(description = "菜品状态（1上架/0下架）", example = "1")
    private Integer status;

    @Schema(description = "每百克热量值", example = "285")
    private Integer heatPer100g;

    @Schema(description = "荤素（0素菜/1荤菜）", example = "1")
    private Integer isH;

    @Schema(description = "是否推荐（0否/1是）", example = "0")
    private Integer isRecommend;

    @Schema(description = "是否精选（0否/1是）", example = "0")
    private Integer isSelected;

    @Schema(description = "温馨提示", example = "微辣，适合大众口味；含有花生，过敏者慎用")
    private String tips;

    @Schema(description = "销售时段（1午餐/2晚餐/3全天）", example = "1")
    private Integer salesCycle;

    @Schema(description = "日库存量", example = "50")
    private Integer dailyStock;

    @Schema(description = "累计销量", example = "1288")
    private Integer cumulativeSales;

    @Schema(description = "月销售量", example = "128")
    private Integer monthlySales;

    @Schema(description = "菜品分类（1普通/2推荐/3精选）", example = "1")
    private Integer category;

    @Schema(description = "点赞数量", example = "10")
    private Integer likeCount;

    @Schema(description = "踩数量", example = "2")
    private Integer dislikeCount;

    @Schema(description = "平均评分（0-5分）", example = "4.5")
    private BigDecimal rating;

    @Schema(description = "评分次数", example = "256")
    private Integer ratingCount;

    @Schema(description = "最近评分时间")
    private LocalDateTime lastRatedAt;

    @Schema(description = "缓存评分统计（JSON格式）")
    private Map<String, String> cachedRating;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
