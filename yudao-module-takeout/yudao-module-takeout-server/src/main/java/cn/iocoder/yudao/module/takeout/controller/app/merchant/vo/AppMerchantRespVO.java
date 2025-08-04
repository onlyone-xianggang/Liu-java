package cn.iocoder.yudao.module.takeout.controller.app.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "用户 App - 商家信息 Response VO")
@Data
public class AppMerchantRespVO {

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "商家名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "川味餐厅")
    private String name;

    @Schema(description = "封面图片", example = "https://www.iocoder.cn/merchant-cover.jpg")
    private String coverImage;

    @Schema(description = "省份", example = "北京市")
    private String province;

    @Schema(description = "城市", example = "北京市")
    private String city;

    @Schema(description = "区县", example = "海淀区")
    private String district;

    @Schema(description = "详细地址", example = "中关村大街1号")
    private String addressDetail;

    @Schema(description = "纬度", example = "39.908860")
    private BigDecimal latitude;

    @Schema(description = "经度", example = "116.397390")
    private BigDecimal longitude;

    @Schema(description = "联系电话", example = "010-12345678")
    private String contactPhone;

    @Schema(description = "营业状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer businessStatus;

    @Schema(description = "推荐菜品数量", example = "12")
    private Integer recommendedDishCount;

    @Schema(description = "距离（公里）", example = "2.5")
    private Double distance;

}