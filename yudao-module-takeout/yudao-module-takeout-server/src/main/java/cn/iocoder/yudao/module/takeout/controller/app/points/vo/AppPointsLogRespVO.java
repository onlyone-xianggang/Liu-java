package cn.iocoder.yudao.module.takeout.controller.app.points.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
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

    @Schema(description = "积分数量（原始字段）", example = "10")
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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    // ===== 现有积分（获得）展示字段 =====

    @Schema(description = "获得积分日期", example = "2026-10-11 12:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime earnDate;

    @Schema(description = "获得积分数量", example = "1")
    private Integer pointsAmount;

    @Schema(description = "获得积分方式", example = "抽奖获得积分")
    private String earnMethod;

    @Schema(description = "当前账户有效积分总数", example = "120")
    private Integer validTotal;

    // ===== 已用积分展示字段 =====

    @Schema(description = "积分使用场景：0=快餐抵扣", example = "0")
    private Integer useScene;

    @Schema(description = "积分使用场景名称", example = "快餐抵扣")
    private String useSceneName;

    @Schema(description = "积分消耗数量", example = "500")
    private Integer pointsConsume;

    @Schema(description = "积分消耗日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime consumeDate;

    @Schema(description = "抵扣金额（元），100积分=1元", example = "5")
    private Double deductAmount;

}
