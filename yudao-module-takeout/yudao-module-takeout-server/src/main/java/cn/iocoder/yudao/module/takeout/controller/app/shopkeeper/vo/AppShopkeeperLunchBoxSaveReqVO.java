package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Schema(description = "用户 App - 店主创建/更新餐盒 Request VO")
@Data
public class AppShopkeeperLunchBoxSaveReqVO {

    @Schema(description = "餐盒ID（更新时必填）", example = "12")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "餐盒名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "大份盒 800g")
    @NotBlank(message = "餐盒名称不能为空")
    @Length(max = 64, message = "餐盒名称长度不能超过64")
    private String name;

    @Schema(description = "展示图URL", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "展示图不能为空")
    @Length(max = 512, message = "展示图URL过长")
    private String img;

    @Schema(description = "容量（克）", requiredMode = Schema.RequiredMode.REQUIRED, example = "800")
    @NotNull(message = "容量不能为空")
    @Min(value = 1, message = "容量必须大于0")
    private Integer capacity;

    @Schema(description = "温馨提示")
    @Length(max = 512, message = "温馨提示过长")
    private String tips;

    @Schema(description = "是否可微波：1是/0否", example = "1")
    private Integer isMicrowave;

    @Schema(description = "餐盒费（分）", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "餐盒费不能为空")
    @Min(value = 0, message = "餐盒费不能为负")
    private Integer price;

    @Schema(description = "状态：0停用/1启用", example = "1")
    private Integer status;

    @Schema(description = "排序", example = "0")
    private Integer sortOrder;

    @Schema(description = "复制菜单来源餐盒ID（仅创建时有效）", example = "12")
    private Long copyFromLunchBoxId;

}
