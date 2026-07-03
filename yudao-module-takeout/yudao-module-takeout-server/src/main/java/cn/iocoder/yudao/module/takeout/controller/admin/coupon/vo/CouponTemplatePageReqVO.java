package cn.iocoder.yudao.module.takeout.controller.admin.coupon.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 优惠券模板分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CouponTemplatePageReqVO extends PageParam {

    @Schema(description = "商家ID", example = "1")
    private Long merchantId;

    @Schema(description = "名称", example = "满50减10")
    private String name;

    @Schema(description = "类型", example = "2")
    private Integer type;

    @Schema(description = "状态", example = "1")
    private Integer status;

}
