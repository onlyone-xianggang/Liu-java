package cn.iocoder.yudao.module.takeout.controller.app.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 商家列表 Request VO")
@Data
public class AppMerchantListReqVO {

    @Schema(description = "商家名称", example = "川味餐厅")
    private String name;

    @Schema(description = "省份", example = "北京市")
    private String province;

    @Schema(description = "城市", example = "北京市")
    private String city;

    @Schema(description = "区县", example = "海淀区")
    private String district;

    @Schema(description = "菜系ID", example = "1")
    private Long cuisineId;

    @Schema(description = "纬度", example = "39.908860")
    private Double latitude;

    @Schema(description = "经度", example = "116.397390")
    private Double longitude;

    @Schema(description = "搜索半径（公里）", example = "5")
    private Integer radius;

}