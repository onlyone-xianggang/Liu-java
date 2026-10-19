package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import java.util.List;

/**
 * 店主更新菜品 Request VO
 *
 * @author 芋道源码
 */
@Schema(description = "用户 App - 店主更新菜品 Request VO")
@Data
public class AppShopkeeperDishUpdateReqVO {

    @Schema(description = "菜品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "菜品ID不能为空")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "菜品名称", example = "宫保鸡丁")
    @Length(max = 100, message = "菜品名称长度不能超过100个字符")
    private String name;

    @Schema(description = "商家菜系ID", example = "1")
    private Long merchantCuisineId;

    @Schema(description = "店主自定义菜系编号。merchantCuisineId 为空或 0 时按此解析", example = "10")
    private Long cuisineId;

    @Schema(description = "菜系名称。编号解析不到时按本店名称匹配", example = "清凉饮品")
    private String cuisineName;

    @Schema(description = "饮品分类ID", example = "1")
    private Long beverageCategoryId;

    @Schema(description = "菜品描述", example = "经典川菜，香辣可口")
    @Length(max = 500, message = "菜品描述长度不能超过500个字符")
    private String description;

    @Schema(description = "封面图片URL列表", example = "[\"https://example.com/dish1.jpg\", \"https://example.com/dish2.jpg\"]")
    private List<String> coverImages;

    // ========== 菜品价格体系（仅菜品使用，单位：分） ==========

    @Schema(description = "一格价格（分）", example = "800")
    @Min(value = 1, message = "一格价格必须大于0")
    private Integer framePrice;

    @Schema(description = "一格材料用量（克）", example = "120")
    private Integer framePortion;

    @Schema(description = "小份价格（分）", example = "1800")
    @Min(value = 1, message = "小份价格必须大于0")
    private Integer smallPortionPrice;

    @Schema(description = "小份材料用量（克）", example = "280")
    private Integer smallPortion;

    @Schema(description = "标准价格（分）", example = "2800")
    @Min(value = 1, message = "标准价格必须大于0")
    private Integer standardPrice;

    @Schema(description = "标准份材料用量（克）", example = "400")
    private Integer standardPortion;

    // ========== 饮品价格体系（仅饮品使用，单位：分） ==========

    @Schema(description = "饮品价格（分）", example = "500")
    @Min(value = 1, message = "饮品价格必须大于0")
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

    @Schema(description = "温馨提示", example = "微辣，适合大众口味；含有花生，过敏者慎用")
    @Length(max = 200, message = "温馨提示长度不能超过200个字符")
    private String tips;

    @Schema(description = "销售时段（1午餐/2晚餐/3全天）", example = "1")
    private Integer salesCycle;

    @Schema(description = "日库存量", example = "50")
    private Integer dailyStock;

    @Schema(description = "菜品分类（1普通/2推荐/3精选）", example = "1")
    private Integer category;

    @Schema(description = "状态（0草稿/1上架/2下架）", example = "1")
    private Integer status;
}
