package cn.iocoder.yudao.module.takeout.controller.admin.ingredient.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 每日食材新增/修改 Request VO")
@Data
public class IngredientSaveReqVO {

    @Schema(description = "食材展示ID", example = "1")
    private Long id;

    @Schema(description = "关联商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "关联商家ID不能为空")
    private Long merchantId;

    @Schema(description = "图片URL", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://example.com/veg.jpg")
    @NotBlank(message = "图片URL不能为空")
    private String imageUrl;

    @Schema(description = "文字说明", requiredMode = Schema.RequiredMode.REQUIRED, example = "今日新鲜时蔬")
    @NotBlank(message = "文字说明不能为空")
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
