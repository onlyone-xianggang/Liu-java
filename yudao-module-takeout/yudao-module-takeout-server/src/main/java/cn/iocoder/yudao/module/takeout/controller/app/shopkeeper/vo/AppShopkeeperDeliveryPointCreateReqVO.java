package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 店主创建取餐地址 Request VO
 */
@Schema(description = "用户 App - 店主创建取餐地址 Request VO。"
        + "必填：merchantId、detailedAddress（或 addressDetail）、img（或 sceneImages）。")
@Data
public class AppShopkeeperDeliveryPointCreateReqVO {

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "取餐点名称（可不传，默认取详细地址）", example = "A栋大堂")
    private String pointName;

    @Schema(description = "省份（可选）")
    private String province;

    @Schema(description = "城市（可选）")
    private String city;

    @Schema(description = "区县（可选）")
    private String district;

    @Schema(description = "详细地址（可用 detailedAddress）", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "A栋大堂门口左侧")
    @JsonAlias({"detailedAddress"})
    private String addressDetail;

    @Schema(description = "交餐地址照片（可用 img）", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "[\"https://example.com/a.jpg\"]")
    @JsonAlias({"img"})
    private List<String> sceneImages;

    @Schema(description = "纬度（可选）")
    private BigDecimal latitude;

    @Schema(description = "经度（可选）")
    private BigDecimal longitude;

    @Schema(description = "营业时间段")
    private String openHours;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "状态（可不传，默认启用）", example = "1")
    private Integer status;

    @Schema(description = "排序序号", example = "1")
    private Integer sortOrder;

}
