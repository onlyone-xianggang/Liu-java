package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotNull;

/**
 * 店主更新公告 Request VO
 *
 * @author 芋道源码
 */
@Schema(description = "用户 App - 店主更新公告 Request VO")
@Data
public class AppShopkeeperAnnouncementUpdateReqVO {

    @Schema(description = "公告ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "公告ID不能为空")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "公告标题", example = "今日特价优惠")
    @Length(max = 200, message = "公告标题长度不能超过200个字符")
    private String title;

    @Schema(description = "公告内容", example = "今日全场8.8折优惠，欢迎选购")
    @Length(max = 2000, message = "公告内容长度不能超过2000个字符")
    private String content;

    @Schema(description = "公告图片URL", example = "https://example.com/image.jpg")
    private String imageUrl;

    @Schema(description = "状态（0禁用/1启用）", example = "1")
    private Integer status;

    @Schema(description = "排序序号", example = "10")
    private Integer sortOrder;
}
