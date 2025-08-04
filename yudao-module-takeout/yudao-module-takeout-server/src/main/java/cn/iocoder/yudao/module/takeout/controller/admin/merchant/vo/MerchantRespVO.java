package cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 外卖商家 Response VO")
@Data
@ExcelIgnoreUnannotated
public class MerchantRespVO {

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("商家ID")
    private Long id;

    @Schema(description = "商家名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三餐厅")
    @ExcelProperty("商家名称")
    private String name;

    @Schema(description = "营业执照URL", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.iocoder.cn")
    @ExcelProperty("营业执照URL")
    private String licenseUrl;

    @Schema(description = "省份", example = "北京市")
    @ExcelProperty("省份")
    private String province;

    @Schema(description = "城市", example = "北京市")
    @ExcelProperty("城市")
    private String city;

    @Schema(description = "区县", example = "朝阳区")
    @ExcelProperty("区县")
    private String district;

    @Schema(description = "详细地址", example = "三里屯太古里")
    @ExcelProperty("详细地址")
    private String addressDetail;

    @Schema(description = "纬度", example = "39.9042")
    @ExcelProperty("纬度")
    private BigDecimal latitude;

    @Schema(description = "经度", example = "116.4074")
    @ExcelProperty("经度")
    private BigDecimal longitude;

    @Schema(description = "联系电话", example = "13800138000")
    @ExcelProperty("联系电话")
    private String contactPhone;

    @Schema(description = "营业状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("营业状态")
    private Integer businessStatus;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("更新时间")
    private LocalDateTime updateTime;

}