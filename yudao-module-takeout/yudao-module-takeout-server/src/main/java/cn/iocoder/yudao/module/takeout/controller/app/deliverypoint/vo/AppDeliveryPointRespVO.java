package cn.iocoder.yudao.module.takeout.controller.app.deliverypoint.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "用户 App - 取餐点信息 Response VO")
@Data
public class AppDeliveryPointRespVO {

    @Schema(description = "取餐点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long merchantId;

    @Schema(description = "取餐点名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "总部大楼")
    private String pointName;

    @Schema(description = "省份", requiredMode = Schema.RequiredMode.REQUIRED, example = "北京市")
    private String province;

    @Schema(description = "城市", requiredMode = Schema.RequiredMode.REQUIRED, example = "北京市")
    private String city;

    @Schema(description = "区县", requiredMode = Schema.RequiredMode.REQUIRED, example = "海淀区")
    private String district;

    @Schema(description = "详细地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "中关村大街1号")
    private String addressDetail;

    @Schema(description = "完整地址", example = "北京市海淀区中关村大街1号")
    private String fullAddress;

    @Schema(description = "场景图片URL数组")
    private List<String> sceneImages;

    @Schema(description = "交餐地址照片（与 sceneImages 同值）")
    private List<String> img;

    public List<String> getImg() {
        return img != null ? img : sceneImages;
    }

    @Schema(description = "纬度", requiredMode = Schema.RequiredMode.REQUIRED, example = "39.908860")
    private BigDecimal latitude;

    @Schema(description = "经度", requiredMode = Schema.RequiredMode.REQUIRED, example = "116.397390")
    private BigDecimal longitude;

    @Schema(description = "营业时间段", example = "11:40~12:30,17:50~18:20")
    private String openHours;

    @Schema(description = "联系电话", example = "010-87654321")
    private String contactPhone;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "排序序号", example = "1")
    private Integer sortOrder;

    @Schema(description = "距离（公里）", example = "2.5")
    private Double distance;

    @Schema(description = "是否营业", example = "true")
    private Boolean isOpen;

    // ========== 扩展方法 ==========

    public String getFullAddress() {
        if (fullAddress != null) {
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