package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.util.List;

/**
 * 店主更新取餐地址 Request VO
 *
 * @author 芋道源码
 */
@Schema(description = "用户 App - 店主更新取餐地址 Request VO")
@Data
public class AppShopkeeperDeliveryPointUpdateReqVO {

    @Schema(description = "取餐点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "取餐点ID不能为空")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "取餐点名称", example = "三里屯店")
    private String pointName;

    @Schema(description = "省份", example = "北京市")
    private String province;

    @Schema(description = "城市", example = "北京市")
    private String city;

    @Schema(description = "区县", example = "朝阳区")
    private String district;

    @Schema(description = "详细地址", example = "三里屯太古里")
    private String addressDetail;

    @Schema(description = "场景图片URL数组", example = "[\"url1\", \"url2\"]")
    private List<String> sceneImages;

    @Schema(description = "纬度", example = "39.9042")
    private BigDecimal latitude;

    @Schema(description = "经度", example = "116.4074")
    private BigDecimal longitude;

    @Schema(description = "营业时间段", example = "11:40~12:30,17:50~18:20")
    private String openHours;

    @Schema(description = "联系电话", example = "13800138000")
    private String contactPhone;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "排序序号", example = "1")
    private Integer sortOrder;
}
