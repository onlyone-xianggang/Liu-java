package cn.iocoder.yudao.module.takeout.controller.app.cart.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

@Schema(description = "用户 App - 购物车结算 Request VO")
@Data
public class AppCartSettlementReqVO {

    @Schema(description = "购物车项ID列表", requiredMode = Schema.RequiredMode.REQUIRED, example = "[1024, 2048]")
    @NotEmpty(message = "购物车项ID列表不能为空")
    private List<Long> cartIds;

    @Schema(description = "优惠券ID", example = "1024")
    private Long couponId;

    @Schema(description = "备注", example = "统一要求微辣")
    private String remark;

}