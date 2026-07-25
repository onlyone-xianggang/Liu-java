package cn.iocoder.yudao.module.takeout.controller.admin.ingredient.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 每日食材 Response VO")
@Data
public class IngredientRespVO {

    @Schema(description = "食材展示ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "关联商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long merchantId;

    @Schema(description = "图片URL", requiredMode = Schema.RequiredMode.REQUIRED)
    private String imageUrl;

    @Schema(description = "文字说明", requiredMode = Schema.RequiredMode.REQUIRED)
    private String description;

    @Schema(description = "拍摄日期", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate photoDate;

    @Schema(description = "状态（0禁用/1启用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "排序序号", example = "10")
    private Integer sortOrder;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
