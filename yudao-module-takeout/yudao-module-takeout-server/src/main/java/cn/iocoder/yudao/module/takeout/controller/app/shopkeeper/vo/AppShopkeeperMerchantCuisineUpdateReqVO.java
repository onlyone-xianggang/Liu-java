package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "用户 App - 店主更新商家菜系 Request VO")
@Data
public class AppShopkeeperMerchantCuisineUpdateReqVO {

    @Schema(description = "关联ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "菜系ID不能为空")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "菜系ID（店主自定义，本店内不可与已有记录重复）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "菜系ID不能为空")
    private Long cuisineId;

    @Schema(description = "菜系名称（店主自定义，本店内不可与已有记录重复）", requiredMode = Schema.RequiredMode.REQUIRED, example = "经典川菜")
    @NotEmpty(message = "菜系名称不能为空")
    private String name;

    @Schema(description = "封面图片URL")
    private String coverImage;

    @Schema(description = "排序序号", example = "1")
    private Integer sortOrder;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

}
