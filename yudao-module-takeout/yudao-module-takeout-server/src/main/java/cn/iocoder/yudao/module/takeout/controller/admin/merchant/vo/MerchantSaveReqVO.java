package cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 外卖商家新增/修改 Request VO")
@Data
public class MerchantSaveReqVO {

    @Schema(description = "商家ID", example = "1024")
    private Long id;

    @Schema(description = "商家名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三餐厅")
    @NotEmpty(message = "商家名称不能为空")
    private String name;

    @Schema(description = "营业执照URL", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.iocoder.cn")
    @NotEmpty(message = "营业执照URL不能为空")
    private String licenseUrl;

    @Schema(description = "省份", example = "北京市")
    private String province;

    @Schema(description = "城市", example = "北京市")
    private String city;

    @Schema(description = "区县", example = "朝阳区")
    private String district;

    @Schema(description = "详细地址", example = "三里屯太古里")
    private String addressDetail;

    @Schema(description = "纬度", example = "39.9042")
    private BigDecimal latitude;

    @Schema(description = "经度", example = "116.4074")
    private BigDecimal longitude;

    @Schema(description = "联系电话", example = "13800138000")
    private String contactPhone;

    @Schema(description = "营业状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "营业状态不能为空")
    private Integer businessStatus;

    @Schema(description = "店主会员用户ID", example = "285")
    private Long ownerUserId;

}