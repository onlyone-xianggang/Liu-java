package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 店主取餐地址信息 Response VO
 *
 * @author 芋道源码
 */
@Schema(description = "用户 App - 店主取餐地址信息 Response VO")
@Data
public class AppShopkeeperDeliveryPointRespVO {

    @Schema(description = "取餐点ID", example = "1")
    private Long id;

    @Schema(description = "商家ID", example = "1")
    private Long merchantId;

    @Schema(description = "取餐点名称", example = "一号食堂")
    private String pointName;

    @Schema(description = "省份", example = "广东省")
    private String province;

    @Schema(description = "城市", example = "深圳市")
    private String city;

    @Schema(description = "区县", example = "南山区")
    private String district;

    @Schema(description = "详细地址", example = "科技园南区深南大道9988号1楼")
    private String addressDetail;

    @Schema(description = "完整地址")
    private String fullAddress;

    @Schema(description = "场景图片URL数组")
    private List<String> sceneImages;

    @Schema(description = "交餐地址照片（与 sceneImages 同值，兼容创建入参字段名 img）")
    private List<String> img;

    public List<String> getImg() {
        return img != null ? img : sceneImages;
    }

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "营业时间段", example = "11:00-13:30")
    private String openHours;

    @Schema(description = "联系电话", example = "13800138000")
    private String contactPhone;

    @Schema(description = "状态（1启用/0禁用）", example = "1")
    private Integer status;

    @Schema(description = "排序", example = "1")
    private Integer sortOrder;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    public String getFullAddress() {
        if (fullAddress != null && !fullAddress.isEmpty()) {
            return fullAddress;
        }
        StringBuilder sb = new StringBuilder();
        if (province != null) sb.append(province);
        if (city != null) sb.append(city);
        if (district != null) sb.append(district);
        if (addressDetail != null) sb.append(addressDetail);
        return sb.toString();
    }

}
