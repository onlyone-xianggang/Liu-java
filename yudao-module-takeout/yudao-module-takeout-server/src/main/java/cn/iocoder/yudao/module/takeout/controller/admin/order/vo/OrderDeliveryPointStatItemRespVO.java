package cn.iocoder.yudao.module.takeout.controller.admin.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 取餐点订单统计项")
@Data
public class OrderDeliveryPointStatItemRespVO {

    @Schema(description = "取餐点ID", example = "1")
    private Long deliveryPointId;

    @Schema(description = "取餐点名称", example = "总部大楼")
    private String deliveryPointName;

    @Schema(description = "订单数", example = "18")
    private Long orderCount;

    @Schema(description = "实付金额（分）", example = "320000")
    private Long payAmount;

}
