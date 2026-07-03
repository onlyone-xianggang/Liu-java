package cn.iocoder.yudao.module.takeout.controller.admin.weekmenu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 周菜谱新增/修改 Request VO")
@Data
public class WeekMenuSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "星期几（0周一/1周二/.../5周六）", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "星期几不能为空")
    @Min(value = 0, message = "星期几最小为0")
    @Max(value = 5, message = "星期几最大为5")
    private Integer dayOfWeek;

    @Schema(description = "菜品ID列表")
    private List<Long> dishIds;

    @Schema(description = "状态 0禁用/1启用")
    private Integer status;

}
