package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * 店主注册 Request VO
 *
 * @author 芋道源码
 */
@Schema(description = "用户 App - 店主注册 Request VO")
@Data
public class AppShopkeeperRegisterReqVO {

    @Schema(description = "店主用户ID", hidden = true)
    private Long ownerUserId; // 这个由系统自动设置，不需要前端传

    @Schema(description = "商家名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "美味餐厅")
    @NotBlank(message = "商家名称不能为空")
    @Length(max = 100, message = "商家名称长度不能超过100个字符")
    private String name;

    @Schema(description = "营业执照URL", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://example.com/license.jpg")
    @NotBlank(message = "营业执照不能为空")
    private String licenseUrl;

    @Schema(description = "省份", requiredMode = Schema.RequiredMode.REQUIRED, example = "广东省")
    @NotBlank(message = "省份不能为空")
    private String province;

    @Schema(description = "城市", requiredMode = Schema.RequiredMode.REQUIRED, example = "深圳市")
    @NotBlank(message = "城市不能为空")
    private String city;

    @Schema(description = "区县", requiredMode = Schema.RequiredMode.REQUIRED, example = "南山区")
    @NotBlank(message = "区县不能为空")
    private String district;

    @Schema(description = "详细地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "科技园一路1号")
    @NotBlank(message = "详细地址不能为空")
    private String addressDetail;

    @Schema(description = "纬度", example = "22.547")
    private BigDecimal latitude;

    @Schema(description = "经度", example = "114.085")
    private BigDecimal longitude;

    @Schema(description = "联系电话", requiredMode = Schema.RequiredMode.REQUIRED, example = "13800138000")
    @NotBlank(message = "联系电话不能为空")
    private String contactPhone;

    @Schema(description = "营业状态（1营业/0歇业）", example = "1")
    private Integer businessStatus = 1; // 默认营业
}
