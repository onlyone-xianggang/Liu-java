package cn.iocoder.yudao.module.takeout.controller.app.lottery.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户 App - 抽奖规则响应 VO")
@Data
public class AppLotteryRulesRespVO {

    @Schema(description = "活动ID", example = "1024")
    private Long activityId;

    @Schema(description = "活动名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "每日幸运抽奖")
    private String activityName;

    @Schema(description = "活动描述", example = "每日免费抽奖，好礼等你拿！")
    private String description;

    @Schema(description = "规则说明", example = "1. 每天有1次免费抽奖机会\\n2. 观看广告可获得额外3次机会")
    private String rulesText;

    @Schema(description = "奖品说明", example = "奖品包括优惠券、积分、现金等")
    private String prizeDescription;

    @Schema(description = "每日免费次数", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer dailyFreeCount;

    @Schema(description = "广告奖励次数", requiredMode = Schema.RequiredMode.REQUIRED, example = "3")
    private Integer adRewardCount;

    @Schema(description = "是否激活", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean isActive;

    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
