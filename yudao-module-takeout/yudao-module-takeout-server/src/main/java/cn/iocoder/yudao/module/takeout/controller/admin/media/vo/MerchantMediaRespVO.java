package cn.iocoder.yudao.module.takeout.controller.admin.media.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 商家厨房多媒体 Response VO")
@Data
@ExcelIgnoreUnannotated
public class MerchantMediaRespVO {

    @Schema(description = "媒体ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("媒体ID")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("商家ID")
    private Long merchantId;

    @Schema(description = "媒体类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("媒体类型")
    private Integer mediaType;

    @Schema(description = "资源URL", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.iocoder.cn/media.jpg")
    @ExcelProperty("资源URL")
    private String mediaUrl;

    @Schema(description = "缩略图URL", example = "https://www.iocoder.cn/thumbnail.jpg")
    @ExcelProperty("缩略图URL")
    private String thumbnailUrl;

    @Schema(description = "媒体标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "厨房展示")
    @ExcelProperty("媒体标题")
    private String title;

    @Schema(description = "描述内容", example = "展示我们的厨房环境和制作过程")
    @ExcelProperty("描述内容")
    private String description;

    @Schema(description = "排序序号", example = "1")
    @ExcelProperty("排序序号")
    private Integer sortOrder;

    @Schema(description = "视频时长（秒）", example = "120")
    @ExcelProperty("视频时长")
    private Integer duration;

    @Schema(description = "直播状态", example = "0")
    @ExcelProperty("直播状态")
    private Integer liveStatus;

    @Schema(description = "直播计划开始时间", example = "2025-01-01 10:00:00")
    @ExcelProperty("直播开始时间")
    private LocalDateTime scheduledStart;

    @Schema(description = "直播计划结束时间", example = "2025-01-01 12:00:00")
    @ExcelProperty("直播结束时间")
    private LocalDateTime scheduledEnd;

    @Schema(description = "审核状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("审核状态")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("更新时间")
    private LocalDateTime updateTime;

    // ========== 扩展字段 ==========

    @Schema(description = "商家名称", example = "川味餐厅")
    @ExcelProperty("商家名称")
    private String merchantName;

    @Schema(description = "媒体类型名称", example = "图片")
    @ExcelProperty("媒体类型名称")
    private String mediaTypeName;

    @Schema(description = "直播状态名称", example = "直播中")
    @ExcelProperty("直播状态名称")
    private String liveStatusName;

    @Schema(description = "审核状态名称", example = "已通过")
    @ExcelProperty("审核状态名称")
    private String statusName;

}