package cn.iocoder.yudao.module.takeout.controller.admin.dish.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 外卖菜品分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class DishPageReqVO extends PageParam {

    @Schema(description = "商家ID", example = "1024")
    private Long merchantId;

    @Schema(description = "所属餐盒ID", example = "12")
    private Long lunchBoxId;

    @Schema(description = "商家菜系ID", example = "2048")
    private Long merchantCuisineId;

    @Schema(description = "饮品分类ID", example = "3072")
    private Long beverageCategoryId;

    @Schema(description = "菜品名称", example = "宫保鸡丁")
    private String name;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "菜品分类", example = "2")
    private Integer category;

    @Schema(description = "销售时段", example = "3")
    private Integer salesCycle;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}