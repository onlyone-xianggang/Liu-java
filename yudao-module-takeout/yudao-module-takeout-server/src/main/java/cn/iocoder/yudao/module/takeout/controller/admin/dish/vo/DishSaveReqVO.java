package cn.iocoder.yudao.module.takeout.controller.admin.dish.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "管理后台 - 外卖菜品新增/修改 Request VO")
@Data
public class DishSaveReqVO {

    @Schema(description = "菜品ID", example = "1024")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "所属餐盒ID", example = "12")
    private Long lunchBoxId;

    @Schema(description = "商家菜系ID", example = "2048")
    private Long merchantCuisineId;

    @Schema(description = "店主自定义菜系编号。merchantCuisineId 为空或 0 时按此解析", example = "10")
    private Long cuisineId;

    @Schema(description = "菜系名称。编号解析不到时按本店名称匹配", example = "清凉饮品")
    private String cuisineName;

    @Schema(description = "饮品分类ID", example = "3072")
    private Long beverageCategoryId;

    @Schema(description = "菜品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "宫保鸡丁")
    @NotEmpty(message = "菜品名称不能为空")
    private String name;

    @Schema(description = "封面图URL数组", requiredMode = Schema.RequiredMode.REQUIRED, example = "[\"url1\", \"url2\"]")
    @NotEmpty(message = "封面图不能为空")
    private List<String> coverImages;

    @Schema(description = "菜品描述", example = "经典川菜，香辣可口")
    private String description;

    // ========== 菜品价格体系（仅菜品使用，单位：分） ==========

    @Schema(description = "一格价格", example = "500")
    private Integer framePrice;

    @Schema(description = "一格材料用量（克）", example = "50")
    private Integer framePortion;

    @Schema(description = "小份价格", example = "1200")
    private Integer smallPortionPrice;

    @Schema(description = "小份材料用量（克）", example = "150")
    private Integer smallPortion;

    @Schema(description = "标准价格", example = "2000")
    private Integer standardPrice;

    @Schema(description = "标准份材料用量（克）", example = "250")
    private Integer standardPortion;

    // ========== 饮品价格体系（仅饮品使用，单位：分） ==========

    @Schema(description = "饮品价格", example = "500")
    private Integer beveragePrice;

    @Schema(description = "饮品规格", example = "500ml")
    private String beverageSpecification;

    // ========== 通用字段 ==========

    @Schema(description = "折扣价", example = "1800")
    private Integer discountPrice;

    @Schema(description = "每百克热量值", example = "200")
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
    @NotNull(message = "销售时段不能为空")
    private Integer salesCycle;

    @Schema(description = "日库存量", example = "100")
    private Integer dailyStock;

    @Schema(description = "菜品分类", example = "1")
    private Integer category;

    @Schema(description = "状态", example = "1")
    private Integer status;

}