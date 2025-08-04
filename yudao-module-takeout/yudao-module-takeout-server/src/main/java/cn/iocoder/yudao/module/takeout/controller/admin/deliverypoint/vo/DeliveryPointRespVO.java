package cn.iocoder.yudao.module.takeout.controller.admin.deliverypoint.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 外卖取餐点 Response VO")
@Data
@ExcelIgnoreUnannotated
public class DeliveryPointRespVO {

    @Schema(description = "取餐点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("取餐点ID")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("商家ID")
    private Long merchantId;

    @Schema(description = "取餐点名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "三里屯店")
    @ExcelProperty("取餐点名称")
    private String pointName;

    @Schema(description = "省份", requiredMode = Schema.RequiredMode.REQUIRED, example = "北京市")
    @ExcelProperty("省份")
    private String province;

    @Schema(description = "城市", requiredMode = Schema.RequiredMode.REQUIRED, example = "北京市")
    @ExcelProperty("城市")
    private String city;

    @Schema(description = "区县", requiredMode = Schema.RequiredMode.REQUIRED, example = "朝阳区")
    @ExcelProperty("区县")
    private String district;

    @Schema(description = "详细地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "三里屯太古里")
    @ExcelProperty("详细地址")
    private String addressDetail;

    @Schema(description = "场景图片URL数组", example = "[\"url1\", \"url2\"]")
    private String sceneImages;

    @Schema(description = "纬度", requiredMode = Schema.RequiredMode.REQUIRED, example = "39.9042")
    @ExcelProperty("纬度")
    private BigDecimal latitude;

    @Schema(description = "经度", requiredMode = Schema.RequiredMode.REQUIRED, example = "116.4074")
    @ExcelProperty("经度")
    private BigDecimal longitude;

    @Schema(description = "营业时间段", example = "11:40~12:30,17:50~18:20")
    @ExcelProperty("营业时间段")
    private String openHours;

    @Schema(description = "联系电话", example = "13800138000")
    @ExcelProperty("联系电话")
    private String contactPhone;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "排序序号", example = "1")
    @ExcelProperty("排序序号")
    private Integer sortOrder;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("更新时间")
    private LocalDateTime updateTime;

}