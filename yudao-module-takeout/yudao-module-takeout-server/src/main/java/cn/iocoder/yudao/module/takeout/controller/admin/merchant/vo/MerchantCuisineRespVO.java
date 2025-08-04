package cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 商家菜系关联 Response VO")
@Data
@ExcelIgnoreUnannotated
public class MerchantCuisineRespVO {

    @Schema(description = "关联ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("关联ID")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("商家ID")
    private Long merchantId;

    @Schema(description = "菜系ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @ExcelProperty("菜系ID")
    private Long cuisineId;

    @Schema(description = "商家自定义菜系名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "特色川菜")
    @ExcelProperty("菜系名称")
    private String name;

    @Schema(description = "封面图片URL", example = "https://www.iocoder.cn/cover.jpg")
    @ExcelProperty("封面图片URL")
    private String coverImage;

    @Schema(description = "排序序号", example = "1")
    @ExcelProperty("排序序号")
    private Integer sortOrder;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("更新时间")
    private LocalDateTime updateTime;

}