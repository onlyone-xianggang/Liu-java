package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Schema(description = "用户 App - 店主轮播图项 Request VO")
@Data
public class AppShopkeeperCarouselItemReqVO {

    @Schema(description = "标题", example = "开业大酬宾")
    private String title;

    @Schema(description = "图片地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://example.com/banner.jpg")
    @NotBlank(message = "轮播图片不能为空")
    private String img;

    @Schema(description = "跳转链接", example = "/pages/main/menu")
    private String link;

    @Schema(description = "排序", example = "1")
    private Integer sort;

}
