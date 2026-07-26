package cn.iocoder.yudao.module.takeout.controller.app.lottery.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 抽奖请求 VO")
@Data
public class AppLotteryDrawReqVO {

    @Schema(description = "抽奖类型：1免费/2广告/3付费", example = "1")
    private Integer drawType;

    @Schema(description = "是否使用广告次数", example = "false")
    private Boolean useAdReward;

    @Schema(description = "付费抽奖支付单编号（drawType=3 必填）", example = "1024")
    private Long payOrderId;

    @Schema(description = "备注", example = "")
    private String remark;
}
