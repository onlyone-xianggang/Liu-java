package cn.iocoder.yudao.module.takeout.controller.admin.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 外卖订单统计 Response VO")
@Data
public class OrderSummaryRespVO {

    @Schema(description = "订单数量", example = "128")
    private Long orderCount;

    @Schema(description = "实付金额合计（分）", example = "560000")
    private Long payAmount;

    @Schema(description = "待支付数量", example = "5")
    private Long unpaidCount;

    @Schema(description = "待取餐数量", example = "12")
    private Long readyCount;

    @Schema(description = "已完成数量", example = "80")
    private Long completedCount;

}
