package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "用户 App - 店主更新餐盒状态 Request VO")
@Data
public class AppShopkeeperLunchBoxUpdateStatusReqVO {

    @Schema(description = "餐盒ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "餐盒ID不能为空")
    private Long id;

    @Schema(description = "状态：0停用/1启用", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "状态不能为空")
    private Integer status;

}
