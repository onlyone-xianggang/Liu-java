package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "用户 App - 店主更新每日食材 Request VO")
@Data
public class AppShopkeeperIngredientUpdateReqVO {

    @Schema(description = "食材展示ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "食材展示ID不能为空")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "图片URL", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "图片URL不能为空")
    private String imageUrl;

    @Schema(description = "文字说明", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "文字说明不能为空")
    @Length(max = 512, message = "文字说明长度不能超过512个字符")
    private String description;

    @Schema(description = "拍摄日期（默认当日）", example = "2026-07-26")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate photoDate;

    @Schema(description = "状态（0禁用/1启用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "排序序号", example = "10")
    private Integer sortOrder;

}
