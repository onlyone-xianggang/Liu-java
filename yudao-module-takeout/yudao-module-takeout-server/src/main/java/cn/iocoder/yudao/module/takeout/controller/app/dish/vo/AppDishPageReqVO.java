package cn.iocoder.yudao.module.takeout.controller.app.dish.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "用户 App - 菜品分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AppDishPageReqVO extends PageParam {

    @Schema(description = "菜品名称", example = "宫保鸡丁")
    private String name;

    @Schema(description = "商家ID", example = "1024")
    private Long merchantId;

    @Schema(description = "商家菜系ID", example = "1")
    private Long merchantCuisineId;

    @Schema(description = "饮品分类ID", example = "1")
    private Long beverageCategoryId;

    @Schema(description = "销售时段", example = "1")
    private Integer salesCycle;

    @Schema(description = "菜品分类", example = "2")
    private Integer category;

    @Schema(description = "最低价格（分）", example = "1000")
    private Integer minPrice;

    @Schema(description = "最高价格（分）", example = "5000")
    private Integer maxPrice;

    @Schema(description = "最低评分", example = "4.0")
    private Double minRating;

}