package cn.iocoder.yudao.module.takeout.controller.app.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 订单创建 Request VO")
@Data
public class AppOrderCreateReqVO extends AppOrderSettlementReqVO {

    @Schema(description = "用户备注", example = "请尽快制作，谢谢")
    private String userRemark;

}