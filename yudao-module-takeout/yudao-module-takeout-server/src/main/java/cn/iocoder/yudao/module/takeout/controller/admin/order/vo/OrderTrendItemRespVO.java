package cn.iocoder.yudao.module.takeout.controller.admin.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Schema(description = "管理后台 - 外卖订单趋势项")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderTrendItemRespVO {

    @Schema(description = "取餐日期", example = "2026-05-25")
    private LocalDate date;

    @Schema(description = "订单数", example = "32")
    private Long orderCount;

    @Schema(description = "实付金额（分）", example = "560000")
    private Long payAmount;

}
