package cn.iocoder.yudao.module.takeout.controller.app.lottery.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "用户 App - 抽奖配置响应 VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppLotteryConfigRespVO {

    @Schema(description = "活动ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long activityId;

    @Schema(description = "活动名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "幸运大转盘")
    private String activityName;

    @Schema(description = "奖项列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<LotteryAward> awards;

    @Schema(description = "活动规则列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<LotteryRule> rules;

    @Schema(description = "剩余抽奖次数", requiredMode = Schema.RequiredMode.REQUIRED, example = "3")
    private Integer remainingChances;

    @Schema(description = "每日总次数", requiredMode = Schema.RequiredMode.REQUIRED, example = "3")
    private Integer totalChances;

    @Schema(description = "付费抽奖单价（分，0=未开启）", example = "100")
    private Integer paidLotteryPrice;

    @Schema(description = "下次免费时间", example = "2025-01-01T00:00:00")
    private LocalDateTime nextFreeTime;

    @Schema(description = "活动状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LotteryAward {
        @Schema(description = "奖项ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        private Integer id;

        @Schema(description = "奖项名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "12元现金券")
        private String label;

        @Schema(description = "奖品类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "COUPON")
        private String type;

        @Schema(description = "奖品值", example = "1200")
        private Integer value;

        @Schema(description = "中奖概率", example = "100")
        private Integer probability;

        @Schema(description = "剩余库存", example = "100")
        private Integer stock;

        @Schema(description = "奖品图标", example = "http://example.com/icon.png")
        private String icon;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LotteryRule {
        @Schema(description = "规则ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        private Integer id;

        @Schema(description = "规则文本", requiredMode = Schema.RequiredMode.REQUIRED, example = "每人每天一次免费抽奖机会")
        private String text;
    }
}
