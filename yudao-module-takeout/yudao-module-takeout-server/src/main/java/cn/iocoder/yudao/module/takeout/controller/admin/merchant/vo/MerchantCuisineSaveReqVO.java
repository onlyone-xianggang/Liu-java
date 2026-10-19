package cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - 商家菜系关联新增/修改 Request VO")
@Data
public class MerchantCuisineSaveReqVO {

    @Schema(description = "关联ID", example = "1024")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "菜系ID（店主自定义，本店内不可与已有记录重复）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "菜系ID不能为空")
    private Long cuisineId;

    @Schema(description = "菜系名称（店主自定义，本店内不可与已有记录重复）", requiredMode = Schema.RequiredMode.REQUIRED, example = "特色川菜")
    @NotEmpty(message = "菜系名称不能为空")
    private String name;

    @Schema(description = "封面图片URL", example = "https://www.iocoder.cn/cover.jpg")
    private String coverImage;

    @Schema(description = "排序序号", example = "1")
    private Integer sortOrder;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

}