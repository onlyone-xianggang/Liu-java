package cn.iocoder.yudao.module.takeout.controller.app.lottery.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户 App - 中奖者响应 VO")
@Data
public class AppWinnerRespVO {

    @Schema(description = "记录ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "用户昵称（脱敏）", requiredMode = Schema.RequiredMode.REQUIRED, example = "用户12***5")
    private String userNickname;

    @Schema(description = "奖品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "10元优惠券")
    private String prizeName;

    @Schema(description = "奖品类型", example = "1")
    private Integer prizeType;

    @Schema(description = "中奖时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime winTime;
}
