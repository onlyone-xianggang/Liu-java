package cn.iocoder.yudao.module.takeout.controller.admin.lottery.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "管理后台 - 用户抽奖记录 Response VO")
@Data
public class LotteryRecordRespVO {

    @Schema(description = "记录ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "29672")
    private Long id;

    @Schema(description = "关联用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12345")
    private Long userId;

    @Schema(description = "关联活动ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long activityId;

    @Schema(description = "抽奖类型（1免费/2广告奖励/3付费）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer lotteryType;

    @Schema(description = "奖品类型", example = "coupon")
    private String prizeType;

    @Schema(description = "奖品名称", example = "5元优惠券")
    private String prizeName;

    @Schema(description = "奖品价值", example = "500")
    private Integer prizeValue;

    @Schema(description = "奖品详情（JSON格式）", example = "{\"couponId\":123}")
    private Map<String, Object> prizeDetail;

    @Schema(description = "是否中奖（0未中奖/1中奖）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer isWinning;

    @Schema(description = "领取状态（0待领取/1已领取/2已过期）", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Integer status;

    @Schema(description = "领取时间")
    private LocalDateTime claimedTime;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}