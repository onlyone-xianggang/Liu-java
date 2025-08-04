package cn.iocoder.yudao.module.takeout.controller.admin.media.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 商家厨房多媒体新增/修改 Request VO")
@Data
public class MerchantMediaSaveReqVO {

    @Schema(description = "媒体ID", example = "1024")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "媒体类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "媒体类型不能为空")
    private Integer mediaType;

    @Schema(description = "资源URL", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.iocoder.cn/media.jpg")
    @NotEmpty(message = "资源URL不能为空")
    private String mediaUrl;

    @Schema(description = "缩略图URL", example = "https://www.iocoder.cn/thumbnail.jpg")
    private String thumbnailUrl;

    @Schema(description = "媒体标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "厨房展示")
    @NotEmpty(message = "媒体标题不能为空")
    private String title;

    @Schema(description = "描述内容", example = "展示我们的厨房环境和制作过程")
    private String description;

    @Schema(description = "排序序号", example = "1")
    private Integer sortOrder;

    @Schema(description = "视频时长（秒）", example = "120")
    private Integer duration;

    @Schema(description = "直播状态", example = "0")
    private Integer liveStatus;

    @Schema(description = "直播计划开始时间", example = "2025-01-01 10:00:00")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime scheduledStart;

    @Schema(description = "直播计划结束时间", example = "2025-01-01 12:00:00")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime scheduledEnd;

    @Schema(description = "审核状态", example = "0")
    private Integer status;

}