package cn.iocoder.yudao.module.takeout.controller.admin.dish.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 外卖菜品 Response VO")
@Data
@ExcelIgnoreUnannotated
public class DishRespVO {

    @Schema(description = "菜品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("菜品ID")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("商家ID")
    private Long merchantId;

    @Schema(description = "商家菜系ID", example = "2048")
    @ExcelProperty("菜系ID")
    private Long merchantCuisineId;

    @Schema(description = "饮品分类ID", example = "3072")
    @ExcelProperty("饮品分类ID")
    private Long beverageCategoryId;

    @Schema(description = "菜品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "宫保鸡丁")
    @ExcelProperty("菜品名称")
    private String name;

    @Schema(description = "封面图URL数组", requiredMode = Schema.RequiredMode.REQUIRED, example = "[\"url1\", \"url2\"]")
    private String coverImages;

    @Schema(description = "菜品描述", example = "经典川菜，香辣可口")
    @ExcelProperty("菜品描述")
    private String description;

    // ========== 菜品价格体系（仅菜品使用，单位：分） ==========

    @Schema(description = "一格价格", example = "500")
    @ExcelProperty("一格价格(分)")
    private Integer framePrice;

    @Schema(description = "一格材料用量（克）", example = "50")
    @ExcelProperty("一格用量(克)")
    private Integer framePortion;

    @Schema(description = "小份价格", example = "1200")
    @ExcelProperty("小份价格(分)")
    private Integer smallPortionPrice;

    @Schema(description = "小份材料用量（克）", example = "150")
    @ExcelProperty("小份用量(克)")
    private Integer smallPortion;

    @Schema(description = "标准价格", example = "2000")
    @ExcelProperty("标准价格(分)")
    private Integer standardPrice;

    @Schema(description = "标准份材料用量（克）", example = "250")
    @ExcelProperty("标准用量(克)")
    private Integer standardPortion;

    // ========== 饮品价格体系（仅饮品使用，单位：分） ==========

    @Schema(description = "饮品价格", example = "500")
    @ExcelProperty("饮品价格(分)")
    private Integer beveragePrice;

    @Schema(description = "饮品规格", example = "500ml")
    @ExcelProperty("饮品规格")
    private String beverageSpecification;

    // ========== 通用字段 ==========

    @Schema(description = "折扣价", example = "1800")
    @ExcelProperty("折扣价(分)")
    private Integer discountPrice;

    @Schema(description = "每百克热量值", example = "200")
    @ExcelProperty("热量值")
    private Integer heatPer100g;

    @Schema(description = "荤素（0素菜/1荤菜）", example = "1")
    @ExcelProperty("荤素")
    private Integer isH;

    @Schema(description = "是否推荐（0否/1是）", example = "0")
    @ExcelProperty("是否推荐")
    private Integer isRecommend;

    @Schema(description = "是否精选（0否/1是）", example = "0")
    @ExcelProperty("是否精选")
    private Integer isSelected;

    @Schema(description = "温馨提示", example = "微辣，适合大众口味")
    @ExcelProperty("温馨提示")
    private String tips;

    @Schema(description = "销售时段", requiredMode = Schema.RequiredMode.REQUIRED, example = "3")
    @ExcelProperty("销售时段")
    private Integer salesCycle;

    @Schema(description = "日库存量", example = "100")
    @ExcelProperty("日库存量")
    private Integer dailyStock;

    @Schema(description = "累计销量", example = "500")
    @ExcelProperty("累计销量")
    private Integer cumulativeSales;

    @Schema(description = "月销售量", example = "50")
    @ExcelProperty("月销量")
    private Integer monthlySales;

    @Schema(description = "菜品分类", example = "1")
    @ExcelProperty("菜品分类")
    private Integer category;

    @Schema(description = "状态", example = "1")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "平均评分", example = "4.5")
    @ExcelProperty("平均评分")
    private BigDecimal rating;

    @Schema(description = "评分次数", example = "100")
    @ExcelProperty("评分次数")
    private Integer ratingCount;

    @Schema(description = "最近评分时间")
    @ExcelProperty("最近评分时间")
    private LocalDateTime lastRatedAt;

    @Schema(description = "缓存评分统计")
    private String cachedRating;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("更新时间")
    private LocalDateTime updateTime;

}