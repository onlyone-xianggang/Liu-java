package cn.iocoder.yudao.module.takeout.controller.app.config.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 用餐时间响应 VO")
@Data
public class AppMealTimeRespVO {

    @Schema(description = "时段编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer timeSlot;

    @Schema(description = "时段名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "午餐")
    private String timeSlotName;

    @Schema(description = "下单开始时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "09:00")
    private String orderStartTime;

    @Schema(description = "下单结束时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "11:30")
    private String orderEndTime;

    @Schema(description = "取餐开始时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "11:40")
    private String pickupStartTime;

    @Schema(description = "取餐结束时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "12:30")
    private String pickupEndTime;

    @Schema(description = "提前下单小时数", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer advanceHours;

    @Schema(description = "提前预订天数", example = "1")
    private Integer orderBeforeDays;

    @Schema(description = "最大接单量", example = "200")
    private Integer maxOrders;

    @Schema(description = "当前已接单量", example = "10")
    private Integer orderCount;

    @Schema(description = "剩余可接单量", example = "190")
    private Integer remainingOrders;

    @Schema(description = "是否启用", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean enabled;
}
