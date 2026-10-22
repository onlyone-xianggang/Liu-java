package cn.iocoder.yudao.module.takeout.controller.admin.deliverypoint.vo;

import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Schema(description = "管理后台 - 外卖取餐点新增/修改 Request VO。"
        + "创建时必填：merchantId、detailedAddress（或 addressDetail）、img（或 sceneImages）。不再要求省市区/经纬度联动。")
@Data
public class DeliveryPointSaveReqVO {

    @Schema(description = "取餐点ID", example = "1024")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "取餐点名称（可不传，默认取详细地址）", example = "三里屯店")
    private String pointName;

    @Schema(description = "省份（可选）", example = "北京市")
    private String province;

    @Schema(description = "城市（可选）", example = "北京市")
    private String city;

    @Schema(description = "区县（可选）", example = "朝阳区")
    private String district;

    @Schema(description = "详细地址（可用 detailedAddress）", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "三里屯太古里南区")
    @JsonAlias({"detailedAddress"})
    private String addressDetail;

    @Schema(description = "交餐地址照片（可用 img）", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "[\"https://example.com/a.jpg\"]")
    @JsonAlias({"img"})
    private List<String> sceneImages;

    @Schema(description = "纬度（可选）", example = "39.9042")
    private BigDecimal latitude;

    @Schema(description = "经度（可选）", example = "116.4074")
    private BigDecimal longitude;

    @Schema(description = "营业时间段", example = "11:40~12:30,17:50~18:20")
    private String openHours;

    @Schema(description = "联系电话", example = "13800138000")
    private String contactPhone;

    @Schema(description = "状态（可不传，默认启用）", example = "1")
    private Integer status;

    @Schema(description = "排序序号", example = "1")
    private Integer sortOrder;

}
