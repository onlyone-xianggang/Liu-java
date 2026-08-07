package cn.iocoder.yudao.module.takeout.controller.app.home.vo;

import cn.iocoder.yudao.module.takeout.controller.app.album.vo.AppAlbumRespVO;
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

    @Schema(description = "每日食材列表（已废弃，固定空列表；请用 ingredientAlbum）", deprecated = true)
    @Deprecated
    private List<AppHomeIngredientRespVO> ingredientList;

    @Schema(description = "每日食材最新快照（title[]/img[]）")
    private AppAlbumRespVO ingredientAlbum;

    @Schema(description = "店铺环境最新快照（title[]/img[]）")
    private AppAlbumRespVO shopEnvAlbum;
}
