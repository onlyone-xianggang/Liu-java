package cn.iocoder.yudao.module.takeout.controller.app.config.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Schema(description = "用户 App - 送餐双项之一")
@Data
public class AppDeliverySlotOptionVO {

    @Schema(description = "餐段 1午餐/2晚餐", example = "1")
    private Integer timeSlot;

    @Schema(description = "餐段名称", example = "午餐")
    private String timeSlotName;

    @Schema(description = "送餐日期", example = "2026-10-06")
    private LocalDate expectedDate;

    @Schema(description = "相对日期文案", example = "明天")
    private String dayLabel;

    @Schema(description = "完整展示文案", example = "明天的午餐（2026-10-06）")
    private String label;

    @Schema(description = "是否默认选中", example = "true")
    private Boolean defaultSelected;

}
