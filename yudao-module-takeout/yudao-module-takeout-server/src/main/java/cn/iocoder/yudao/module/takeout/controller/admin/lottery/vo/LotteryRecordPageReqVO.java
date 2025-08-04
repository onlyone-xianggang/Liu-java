package cn.iocoder.yudao.module.takeout.controller.admin.lottery.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 用户抽奖记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class LotteryRecordPageReqVO extends PageParam {

    @Schema(description = "关联用户ID", example = "12345")
    private Long userId;

    @Schema(description = "关联活动ID", example = "1024")
    private Long activityId;

    @Schema(description = "抽奖类型（1免费/2广告奖励/3付费）", example = "1")
    private Integer lotteryType;

    @Schema(description = "是否中奖（0未中奖/1中奖）", example = "1")
    private Integer isWinning;

    @Schema(description = "领取状态（0待领取/1已领取/2已过期）", example = "0")
    private Integer status;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}