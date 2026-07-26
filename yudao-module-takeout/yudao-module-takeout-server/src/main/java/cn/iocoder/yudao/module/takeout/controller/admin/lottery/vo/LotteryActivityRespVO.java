package cn.iocoder.yudao.module.takeout.controller.admin.lottery.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 抽奖活动 Response VO")
@Data
public class LotteryActivityRespVO {

    @Schema(description = "活动ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "29672")
    private Long id;

    @Schema(description = "关联商家ID（null表示平台活动）", example = "16263")
    private Long merchantId;

    @Schema(description = "活动标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "新年抽奖活动")
    private String title;

    @Schema(description = "活动描述", example = "参与抽奖赢取精美礼品")
    private String description;

    @Schema(description = "开始时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime startTime;

    @Schema(description = "结束时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime endTime;

    @Schema(description = "奖品配置（JSON格式）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[{\"name\":\"一等奖\",\"probability\":0.01,\"count\":10}]")
    private List<PrizeConfigDTO> prizeConfig;

    @Schema(description = "每日免费次数", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer dailyFreeCount;

    @Schema(description = "观看广告奖励次数", example = "1")
    private Integer adRewardCount;

    @Schema(description = "付费抽奖单价（分，0=未开启）", example = "100")
    private Integer paidLotteryPrice;

    @Schema(description = "每日付费抽奖次数上限（0=不限制）", example = "10")
    private Integer dailyPaidCount;

    @Schema(description = "活动状态（0禁用/1启用/2过期）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}