package cn.iocoder.yudao.module.takeout.controller.admin.order.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 外卖订单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class OrderPageReqVO extends PageParam {

    @Schema(description = "订单号", example = "T202501010001")
    private String orderNo;

    @Schema(description = "取餐码", example = "123456")
    private String pickupCode;

    @Schema(description = "商家ID", example = "1024")
    private Long merchantId;

    @Schema(description = "用户ID", example = "2048")
    private Long userId;

    @Schema(description = "订单状态", example = "1")
    private Integer status;

    @Schema(description = "餐段类型", example = "1")
    private Integer mealType;

    @Schema(description = "期望取餐日期开始", example = "2025-01-01")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate expectedDateStart;

    @Schema(description = "期望取餐日期结束", example = "2025-01-31")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate expectedDateEnd;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}