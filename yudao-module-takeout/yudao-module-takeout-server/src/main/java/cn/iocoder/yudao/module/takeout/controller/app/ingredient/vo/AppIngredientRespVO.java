package cn.iocoder.yudao.module.takeout.controller.app.ingredient.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Schema(description = "用户 App - 每日食材 Response VO")
@Data
public class AppIngredientRespVO {

    @Schema(description = "食材展示ID", example = "1")
    private Long id;

    @Schema(description = "图片URL")
    private String imageUrl;

    @Schema(description = "文字说明")
    private String description;

    @Schema(description = "拍摄日期")
    private LocalDate photoDate;

}
