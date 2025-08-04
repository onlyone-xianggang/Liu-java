package cn.iocoder.yudao.module.takeout.controller.admin.announcement.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 商家公告 Response VO")
@Data
public class MerchantAnnouncementRespVO {

    @Schema(description = "公告ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "29672")
    private Long id;

    @Schema(description = "关联商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16263")
    private Long merchantId;

    @Schema(description = "公告标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "重要通知")
    private String title;

    @Schema(description = "公告内容（支持富文本）", requiredMode = Schema.RequiredMode.REQUIRED, example = "<p>这是一条重要通知</p>")
    private String content;

    @Schema(description = "公告图片URL", example = "https://example.com/image.jpg")
    private String imageUrl;

    @Schema(description = "状态（0禁用/1启用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "排序序号", example = "10")
    private Integer sortOrder;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}