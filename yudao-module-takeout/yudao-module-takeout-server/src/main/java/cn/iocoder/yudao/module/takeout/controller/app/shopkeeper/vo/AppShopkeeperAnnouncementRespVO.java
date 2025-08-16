package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 店主公告信息 Response VO
 *
 * @author 芋道源码
 */
@Schema(description = "用户 App - 店主公告信息 Response VO")
@Data
public class AppShopkeeperAnnouncementRespVO {

    @Schema(description = "公告ID", example = "1")
    private Long id;

    @Schema(description = "商家ID", example = "1")
    private Long merchantId;

    @Schema(description = "公告标题", example = "今日特价优惠")
    private String title;

    @Schema(description = "公告内容", example = "今日全场8.8折优惠，欢迎选购")
    private String content;

    @Schema(description = "公告图片URL", example = "https://example.com/image.jpg")
    private String imageUrl;

    @Schema(description = "状态（0禁用/1启用）", example = "1")
    private Integer status;

    @Schema(description = "排序序号", example = "10")
    private Integer sortOrder;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
