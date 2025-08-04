package cn.iocoder.yudao.module.takeout.controller.app.cart.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Schema(description = "用户 App - 购物车更新数量 Request VO")
@Data
public class AppCartUpdateCountReqVO {

    @Schema(description = "购物车项ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "购物车项ID不能为空")
    private Long id;

    @Schema(description = "商品数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "商品数量不能为空")
    private Integer count;

}