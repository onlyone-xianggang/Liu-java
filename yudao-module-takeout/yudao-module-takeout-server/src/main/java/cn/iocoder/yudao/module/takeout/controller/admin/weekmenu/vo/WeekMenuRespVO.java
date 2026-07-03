package cn.iocoder.yudao.module.takeout.controller.admin.weekmenu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 周菜谱 Response VO")
@Data
public class WeekMenuRespVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "商家ID", example = "1")
    private Long merchantId;

    @Schema(description = "星期几（0周一/1周二/.../5周六）", example = "0")
    private Integer dayOfWeek;

    @Schema(description = "菜品配置 JSON")
    private List<Map<String, Object>> menuList;

    @Schema(description = "菜品ID列表")
    private List<Long> dishIds;

    @Schema(description = "状态 0禁用/1启用", example = "1")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
