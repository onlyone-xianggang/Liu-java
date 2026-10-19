package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 店主商家菜系 Response VO")
@Data
public class AppShopkeeperMerchantCuisineRespVO {

    @Schema(description = "商家菜系ID（菜品 merchantCuisineId 指向此字段）")
    private Long id;

    @Schema(description = "商家ID")
    private Long merchantId;

    @Schema(description = "平台基础菜系ID（来自 takeout_cuisine，仅作分类标签）")
    private Long cuisineId;

    @Schema(description = "展示名称（店主上传的 name；用户端/店主端均以此展示）")
    private String cuisineName;

    @Schema(description = "平台基础菜系名称（如川菜/苏菜，来自预设字典）")
    private String baseCuisineName;

    @Schema(description = "商家自定义菜系名称（与 cuisineName 相同，兼容旧字段）")
    private String name;

    @Schema(description = "封面图片URL")
    private String coverImage;

    @Schema(description = "排序序号")
    private Integer sortOrder;

    @Schema(description = "状态")
    private Integer status;

}
