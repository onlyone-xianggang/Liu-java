package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 店主商家菜系 Response VO")
@Data
public class AppShopkeeperMerchantCuisineRespVO {

    @Schema(description = "关联ID")
    private Long id;

    @Schema(description = "商家ID")
    private Long merchantId;

    @Schema(description = "基础菜系ID")
    private Long cuisineId;

    @Schema(description = "基础菜系名称")
    private String cuisineName;

    @Schema(description = "商家自定义菜系名称")
    private String name;

    @Schema(description = "封面图片URL")
    private String coverImage;

    @Schema(description = "排序序号")
    private Integer sortOrder;

    @Schema(description = "状态")
    private Integer status;

}
