package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "用户 App - 店主保存轮播图 Request VO")
@Data
public class AppShopkeeperCarouselSaveReqVO {

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "轮播图列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "轮播图不能为空")
    @Valid
    private List<AppShopkeeperCarouselItemReqVO> slides;

}
