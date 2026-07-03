package cn.iocoder.yudao.module.takeout.controller.app.points.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户 App - 积分流水 Response VO")
@Data
public class AppPointsLogRespVO {

    @Schema(description = "流水ID", example = "1")
    private Long id;

    @Schema(description = "类型（1获得/2使用）", example = "1")
    private Integer type;

    @Schema(description = "积分数量", example = "10")
    private Integer points;

    @Schema(description = "来源描述", example = "抽奖获得积分")
    private String source;

    @Schema(description = "关联订单ID")
    private Long relatedOrderId;

    @Schema(description = "变动后余额快照")
    private Integer balance;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
