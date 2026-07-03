package cn.iocoder.yudao.module.takeout.controller.app.apply.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Schema(description = "用户 App - 配餐地点申请")
@Data
public class AppDeliveryLocationApplyCreateReqVO {

    @Schema(description = "商家ID", example = "1")
    private Long merchantId = 1L;

    @NotBlank(message = "地点名称不能为空")
    private String locationName;

    @NotBlank(message = "详细地址不能为空")
    private String addressDetail;

    private String contactName;

    private String contactPhone;

    @NotNull(message = "期望配餐日期不能为空")
    private LocalDate expectedDate;

    @NotNull(message = "餐段不能为空")
    private Integer mealType;

    @NotNull(message = "配餐份数不能为空")
    @Min(value = 1, message = "配餐份数至少为 1")
    private Integer portionCount;

    @NotBlank(message = "配餐标准不能为空")
    private String mealStandard;

    private String remark;

}
