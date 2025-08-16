package cn.iocoder.yudao.module.takeout.controller.app.config.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 轮播图响应 VO")
@Data
public class AppCarouselRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "标题", example = "新品上市")
    private String title;

    @Schema(description = "图片地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://example.com/image.jpg")
    private String imageUrl;

    @Schema(description = "链接地址", example = "https://example.com")
    private String linkUrl;

    @Schema(description = "链接类型", example = "1")
    private Integer linkType;

    @Schema(description = "排序号", example = "1")
    private Integer sortOrder;
}
