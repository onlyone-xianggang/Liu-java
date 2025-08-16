package cn.iocoder.yudao.module.takeout.controller.app.home.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 精选菜系 Response VO
 *
 * @author 芋道源码
 */
@Schema(description = "用户 App - 精选菜系 Response VO")
@Data
public class AppSelectedCuisineRespVO {

    @Schema(description = "菜系ID", example = "1")
    private Long id;

    @Schema(description = "菜系编号", example = "1")
    private Integer cuisine;

    @Schema(description = "菜系名称", example = "川菜")
    private String name;

    @Schema(description = "菜系图片", example = "http://example.com/cuisine.jpg")
    private String img;
}
