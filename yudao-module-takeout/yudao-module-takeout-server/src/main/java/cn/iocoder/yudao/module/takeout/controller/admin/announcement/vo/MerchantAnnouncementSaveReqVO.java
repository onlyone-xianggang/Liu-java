package cn.iocoder.yudao.module.takeout.controller.admin.announcement.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - 商家公告新增/修改 Request VO")
@Data
public class MerchantAnnouncementSaveReqVO {

    @Schema(description = "公告ID", example = "29672")
    private Long id;

    @Schema(description = "关联商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16263")
    @NotNull(message = "关联商家ID不能为空")
    private Long merchantId;

    @Schema(description = "公告标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "重要通知")
    @NotBlank(message = "公告标题不能为空")
    private String title;

    @Schema(description = "公告内容（支持富文本）", requiredMode = Schema.RequiredMode.REQUIRED, example = "<p>这是一条重要通知</p>")
    @NotBlank(message = "公告内容不能为空")
    private String content;

    @Schema(description = "公告图片URL", example = "https://example.com/image.jpg")
    private String imageUrl;

    @Schema(description = "状态（0禁用/1启用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "排序序号", example = "10")
    private Integer sortOrder;

}