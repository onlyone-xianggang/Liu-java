package cn.iocoder.yudao.module.takeout.controller.app.points.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 积分概览 Response VO")
@Data
public class AppPointsSummaryRespVO {

    @Schema(description = "当前积分余额（member 权威）", example = "120")
    private Integer balance;

    @Schema(description = "当前账户有效积分总数（同 balance）", example = "120")
    private Integer validTotal;

    @Schema(description = "外卖业务累计获得", example = "50")
    private Integer earnedTotal;

    @Schema(description = "外卖业务累计使用", example = "20")
    private Integer usedTotal;

}
