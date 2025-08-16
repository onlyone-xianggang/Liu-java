package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 店主创建公告 Request VO
 *
 * @author 芋道源码
 */
@Schema(description = "用户 App - 店主创建公告 Request VO")
@Data
public class AppShopkeeperAnnouncementCreateReqVO {

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "公告标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "今日特价优惠")
    @NotBlank(message = "公告标题不能为空")
    @Length(max = 200, message = "公告标题长度不能超过200个字符")
    private String title;

    @Schema(description = "公告内容", requiredMode = Schema.RequiredMode.REQUIRED, example = "今日全场8.8折优惠，欢迎选购")
    @NotBlank(message = "公告内容不能为空")
    @Length(max = 2000, message = "公告内容长度不能超过2000个字符")
    private String content;

    @Schema(description = "公告类型（1普通公告/2紧急公告/3优惠公告）", example = "1")
    private Integer type = 1; // 默认普通公告

    @Schema(description = "状态（1启用/0禁用）", example = "1")
    private Integer status = 1; // 默认启用

    @Schema(description = "排序", example = "1")
    private Integer sort = 0;
}
