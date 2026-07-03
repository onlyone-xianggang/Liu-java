package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Schema(description = "用户 App - 店主取餐核销订单 Response VO")
@Data
public class AppShopkeeperOrderPickupRespVO {

    @Schema(description = "订单ID", example = "1024")
    private Long id;

    @Schema(description = "订单号", example = "TO2025052512345678")
    private String orderNo;

    @Schema(description = "取餐码", example = "123456")
    private String pickupCode;

    @Schema(description = "订单状态", example = "3")
    private Integer status;

    @Schema(description = "状态名称", example = "待取餐")
    private String statusName;

    @Schema(description = "餐段类型", example = "1")
    private Integer mealType;

    @Schema(description = "取餐日期", example = "2026-05-25")
    private LocalDate expectedDate;

    @Schema(description = "取餐点名称", example = "总部大楼")
    private String deliveryPointName;

    @Schema(description = "取餐地址", example = "总部大楼 北京市海淀区")
    private String pickupAddress;

    @Schema(description = "实付金额（分）", example = "5000")
    private Integer totalAmount;

}
