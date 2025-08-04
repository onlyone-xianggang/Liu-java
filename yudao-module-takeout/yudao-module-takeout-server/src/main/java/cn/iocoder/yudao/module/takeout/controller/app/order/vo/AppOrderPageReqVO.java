package cn.iocoder.yudao.module.takeout.controller.app.order.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "用户 App - 订单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AppOrderPageReqVO extends PageParam {

    @Schema(description = "订单状态", example = "1")
    private Integer status;

    @Schema(description = "商家ID", example = "1024")
    private Long merchantId;

    @Schema(description = "餐段类型", example = "1")
    private Integer mealType;

}