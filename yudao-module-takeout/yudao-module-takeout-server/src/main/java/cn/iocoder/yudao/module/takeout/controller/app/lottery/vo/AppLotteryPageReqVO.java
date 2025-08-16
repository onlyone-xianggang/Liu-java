package cn.iocoder.yudao.module.takeout.controller.app.lottery.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "用户 App - 抽奖记录分页请求 VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AppLotteryPageReqVO extends PageParam {

    @Schema(description = "活动ID", example = "1024")
    private Long activityId;

    @Schema(description = "是否只查看中奖记录", example = "false")
    private Boolean winningOnly;

}
