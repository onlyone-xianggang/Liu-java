package cn.iocoder.yudao.module.takeout.controller.app.lottery.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 抽奖请求 VO")
@Data
public class AppLotteryDrawReqVO {

    @Schema(description = "抽奖类型", example = "1", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Integer drawType;

    @Schema(description = "是否使用广告次数", example = "false")
    private Boolean useAdReward;

    @Schema(description = "备注", example = "")
    private String remark;
}
