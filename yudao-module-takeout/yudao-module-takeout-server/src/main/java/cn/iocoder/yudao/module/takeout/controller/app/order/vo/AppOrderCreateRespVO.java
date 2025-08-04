package cn.iocoder.yudao.module.takeout.controller.app.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 订单创建 Response VO")
@Data
public class AppOrderCreateRespVO {

    @Schema(description = "订单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "订单流水号", requiredMode = Schema.RequiredMode.REQUIRED, example = "TO2025011512345678")
    private String orderNo;

    @Schema(description = "支付订单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    private Long payOrderId;

    @Schema(description = "应付金额（分）", requiredMode = Schema.RequiredMode.REQUIRED, example = "5000")
    private Integer payPrice;

}