package cn.iocoder.yudao.module.takeout.controller.app.cart.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "用户 App - 购物车更新选中状态 Request VO")
@Data
public class AppCartUpdateSelectedReqVO {

    @Schema(description = "购物车项ID列表", requiredMode = Schema.RequiredMode.REQUIRED, example = "[1024, 2048]")
    @NotEmpty(message = "购物车项ID列表不能为空")
    private List<Long> ids;

    @Schema(description = "是否选中", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    @NotNull(message = "选中状态不能为空")
    private Boolean selected;

}