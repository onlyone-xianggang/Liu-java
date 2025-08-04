package cn.iocoder.yudao.module.takeout.controller.admin.media.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 商家厨房多媒体分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MerchantMediaPageReqVO extends PageParam {

    @Schema(description = "商家ID", example = "1024")
    private Long merchantId;

    @Schema(description = "媒体类型", example = "1")
    private Integer mediaType;

    @Schema(description = "直播状态", example = "1")
    private Integer liveStatus;

    @Schema(description = "审核状态", example = "1")
    private Integer status;

    @Schema(description = "媒体标题", example = "厨房展示")
    private String title;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}