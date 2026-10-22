package cn.iocoder.yudao.module.takeout.controller.app.home.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 今日推荐 Response VO
 *
 * @author 芋道源码
 */
@Schema(description = "用户 App - 今日推荐 Response VO")
@Data
public class AppRecommendationRespVO {

    @Schema(description = "菜品ID", example = "1")
    private Long id;

    @Schema(description = "菜品名称", example = "宫保鸡丁")
    private String name;

    @Schema(description = "店主自定义菜系ID（与菜系列表的 cuisineId 一致）", example = "4")
    private Integer cuisine;

    @Schema(description = "商家菜系主键", example = "2")
    private Long merchantCuisineId;

    @Schema(description = "菜系名称", example = "家常小炒")
    private String cuisineName;

    @Schema(description = "温馨提示", example = "经典川菜，香辣可口")
    private String prompt;

    @Schema(description = "菜品图片", example = "http://example.com/dish.jpg")
    private String img;

    @Schema(description = "菜品价格", example = "28.00")
    private BigDecimal price;
}
