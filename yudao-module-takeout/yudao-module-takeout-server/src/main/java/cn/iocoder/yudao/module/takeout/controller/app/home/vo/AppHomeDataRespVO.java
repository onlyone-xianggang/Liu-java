package cn.iocoder.yudao.module.takeout.controller.app.home.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 首页数据 Response VO
 *
 * @author 芋道源码
 */
@Schema(description = "用户 App - 首页数据 Response VO")
@Data
public class AppHomeDataRespVO {

    @Schema(description = "轮播图列表")
    private List<String> imgList;

    @Schema(description = "通知内容")
    private String notice;

    @Schema(description = "精选菜系列表")
    private List<AppSelectedCuisineRespVO> selectedCuisineList;

    @Schema(description = "今日推荐列表")
    private List<AppRecommendationRespVO> recommendationList;

    @Schema(description = "每日食材列表（仅今日创建）")
    private List<AppHomeIngredientRespVO> ingredientList;
}
