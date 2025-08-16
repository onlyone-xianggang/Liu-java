package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "用户 App - 店铺展示图片请求 VO")
@Data
public class AppShopkeeperDisplayImageReqVO {

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "展示图片URL列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "展示图片不能为空")
    private List<String> imageUrls;

}
