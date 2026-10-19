package cn.iocoder.yudao.module.takeout.controller.app.lottery.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "用户 App - 中奖者响应 VO")
@Data
public class AppWinnerRespVO {

    @Schema(description = "记录ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "用户昵称（脱敏）", requiredMode = Schema.RequiredMode.REQUIRED, example = "用户12***5")
    private String userNickname;

    @Schema(description = "奖品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "10元优惠券")
    private String prizeName;

    @Schema(description = "奖品类型（兼容：1=中奖）", example = "1")
    private Integer prizeType;

    @Schema(description = "奖品类型编码 CASH/COUPON/GIFT/POINTS", example = "COUPON")
    private String prizeTypeCode;

    @Schema(description = "转盘奖项ID", example = "2")
    private Long prizeId;

    @Schema(description = "中奖时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime winTime;

    // 前端期望字段
    @Schema(description = "用户昵称（前端期望字段）", example = "毛毛虾")
    private String name;

    @Schema(description = "用户头像列表（前端期望字段）", example = "[\"http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/avatar.jpg\"]")
    private List<String> img;

    @Schema(description = "奖品名称（前端期望字段）", example = "12元现金券")
    private String winningName;

    @Schema(description = "中奖时间字符串（前端期望字段）", example = "2025-05-02 19:35")
    private String winningTime;
}
