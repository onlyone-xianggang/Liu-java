package cn.iocoder.yudao.module.takeout.controller.app.config.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "用户 App - 送餐双项选择")
@Data
public class AppDeliverySlotRespVO {

    @Schema(description = "当前是否可点餐", example = "true")
    private Boolean orderable;

    @Schema(description = "不可点餐原因")
    private String closedReason;

    @Schema(description = "午餐截止下单", example = "09:40")
    private String lunchCutoffTime;

    @Schema(description = "晚餐截止下单", example = "16:40")
    private String dinnerCutoffTime;

    @Schema(description = "双项选择，固定最多 2 条")
    private List<AppDeliverySlotOptionVO> options;

}
