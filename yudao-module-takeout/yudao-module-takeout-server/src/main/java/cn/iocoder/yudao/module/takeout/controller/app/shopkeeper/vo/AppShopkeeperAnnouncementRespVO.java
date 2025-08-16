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

    @Schema(description = "公告类型（1普通公告/2紧急公告/3优惠公告）", example = "1")
    private Integer type;

    @Schema(description = "公告类型名称", example = "普通公告")
    private String typeName;

    @Schema(description = "状态（1启用/0禁用）", example = "1")
    private Integer status;

    @Schema(description = "状态名称", example = "启用")
    private String statusName;

    @Schema(description = "排序", example = "1")
    private Integer sort;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
