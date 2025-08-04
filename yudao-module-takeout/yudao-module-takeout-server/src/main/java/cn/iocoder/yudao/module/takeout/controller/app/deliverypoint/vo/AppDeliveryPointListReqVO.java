package cn.iocoder.yudao.module.takeout.controller.app.deliverypoint.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 取餐点列表 Request VO")
@Data
public class AppDeliveryPointListReqVO {

    @Schema(description = "商家ID", example = "1024")
    private Long merchantId;

    @Schema(description = "省份", example = "北京市")
    private String province;

    @Schema(description = "城市", example = "北京市")
    private String city;

    @Schema(description = "区县", example = "海淀区")
    private String district;

    @Schema(description = "纬度", example = "39.908860")
    private Double latitude;

    @Schema(description = "经度", example = "116.397390")
    private Double longitude;

    @Schema(description = "搜索半径（公里）", example = "5")
    private Double radius;

}