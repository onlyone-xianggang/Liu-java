package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 店主店铺信息 Response VO
 *
 * @author 芋道源码
 */
@Schema(description = "用户 App - 店主店铺信息 Response VO")
@Data
public class AppShopkeeperInfoRespVO {

    @Schema(description = "商家ID", example = "1")
    private Long id;

    @Schema(description = "店主用户ID", example = "123")
    private Long ownerUserId;

    @Schema(description = "商家名称", example = "美味餐厅")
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

    @Schema(description = "营业状态（1营业/0歇业）", example = "1")
    private Integer businessStatus;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
