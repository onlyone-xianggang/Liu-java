package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 店主更新店铺信息 Request VO
 *
 * @author 芋道源码
 */
@Schema(description = "用户 App - 店主更新店铺信息 Request VO")
@Data
public class AppShopkeeperUpdateReqVO {

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "商家ID不能为空")
    private Long id;

    @Schema(description = "店主用户ID", hidden = true)
    private Long ownerUserId; // 这个由系统自动设置，不需要前端传

    @Schema(description = "商家名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "美味餐厅")
    @NotBlank(message = "商家名称不能为空")
    @Length(max = 100, message = "商家名称长度不能超过100个字符")
    private String name;

    @Schema(description = "营业执照URL", example = "https://example.com/license.jpg")
    private String licenseUrl;

    @Schema(description = "省份", example = "广东省")
    private String province;

    @Schema(description = "城市", example = "深圳市")
    private String city;

    @Schema(description = "区县", example = "南山区")
    private String district;

    @Schema(description = "详细地址", example = "科技园一路1号")
    private String addressDetail;

    @Schema(description = "纬度", example = "22.547")
    private BigDecimal latitude;

    @Schema(description = "经度", example = "114.085")
    private BigDecimal longitude;

    @Schema(description = "联系电话", example = "13800138000")
    private String contactPhone;
}
