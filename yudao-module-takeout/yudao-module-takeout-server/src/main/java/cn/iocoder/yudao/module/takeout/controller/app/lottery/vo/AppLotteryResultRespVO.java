package cn.iocoder.yudao.module.takeout.controller.app.lottery.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户 App - 抽奖结果响应 VO")
@Data
public class AppLotteryResultRespVO {

    @Schema(description = "是否成功", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean success;

    @Schema(description = "活动ID", example = "1024")
    private Long activityId;

    @Schema(description = "活动名称", example = "每日幸运抽奖")
    private String activityName;

    @Schema(description = "奖品ID", example = "1")
    private Long prizeId;

    @Schema(description = "奖品名称", example = "10元优惠券")
    private String prizeName;

    @Schema(description = "奖品类型", example = "1")
    private Integer prizeType;

    @Schema(description = "奖品类型编码", example = "COUPON")
    private String prizeTypeCode;

    @Schema(description = "抽奖记录ID", example = "100")
    private Long recordId;

    @Schema(description = "剩余抽奖次数", example = "0")
    private Integer remainingChances;

    @Schema(description = "奖品价值", example = "1000")
    private Integer prizeValue;

    @Schema(description = "是否中奖", example = "true")
    private Boolean winning;

    @Schema(description = "结果消息", example = "恭喜中奖！")
    private String message;

    @Schema(description = "抽奖时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime drawTime;
}
