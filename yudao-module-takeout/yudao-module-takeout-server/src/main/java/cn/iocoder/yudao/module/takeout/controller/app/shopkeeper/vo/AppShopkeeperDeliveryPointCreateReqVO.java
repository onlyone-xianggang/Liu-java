package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

/**
 * 店主创建取餐地址 Request VO
 *
 * @author 芋道源码
 */
@Schema(description = "用户 App - 店主创建取餐地址 Request VO")
@Data
public class AppShopkeeperDeliveryPointCreateReqVO {

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "取餐点名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "一号食堂")
    @NotBlank(message = "取餐点名称不能为空")
    @Length(max = 100, message = "取餐点名称长度不能超过100个字符")
    private String name;

    @Schema(description = "详细地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "教学楼一层大厅")
    @NotBlank(message = "详细地址不能为空")
    @Length(max = 200, message = "详细地址长度不能超过200个字符")
    private String address;

    @Schema(description = "联系电话", example = "13800138000")
    @Length(max = 20, message = "联系电话长度不能超过20个字符")
    private String contactPhone;

    @Schema(description = "备注信息", example = "工作日12:00-13:00可取餐")
    @Length(max = 500, message = "备注信息长度不能超过500个字符")
    private String remark;

    @Schema(description = "状态（1启用/0禁用）", example = "1")
    private Integer status = 1; // 默认启用

    @Schema(description = "排序", example = "1")
    private Integer sort = 0;


    @Schema(description = "取餐点名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "三里屯店")
    @NotEmpty(message = "取餐点名称不能为空")
    private String pointName;

    @Schema(description = "省份", requiredMode = Schema.RequiredMode.REQUIRED, example = "北京市")
    @NotEmpty(message = "省份不能为空")
    private String province;

    @Schema(description = "城市", requiredMode = Schema.RequiredMode.REQUIRED, example = "北京市")
    @NotEmpty(message = "城市不能为空")
    private String city;

    @Schema(description = "区县", requiredMode = Schema.RequiredMode.REQUIRED, example = "朝阳区")
    @NotEmpty(message = "区县不能为空")
    private String district;

    @Schema(description = "详细地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "三里屯太古里")
    @NotEmpty(message = "详细地址不能为空")
    private String addressDetail;

    @Schema(description = "场景图片URL数组", example = "[\"url1\", \"url2\"]")
    private List<String> sceneImages;

    @Schema(description = "纬度", requiredMode = Schema.RequiredMode.REQUIRED, example = "39.9042")
    @NotNull(message = "纬度不能为空")
    private BigDecimal latitude;

    @Schema(description = "经度", requiredMode = Schema.RequiredMode.REQUIRED, example = "116.4074")
    @NotNull(message = "经度不能为空")
    private BigDecimal longitude;

    @Schema(description = "营业时间段", example = "11:40~12:30,17:50~18:20")
    private String openHours;

}
