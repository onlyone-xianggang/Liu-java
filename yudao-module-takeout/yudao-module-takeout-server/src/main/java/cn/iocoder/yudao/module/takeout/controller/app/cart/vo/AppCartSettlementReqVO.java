package cn.iocoder.yudao.module.takeout.controller.app.cart.vo;

import cn.iocoder.yudao.module.takeout.framework.jackson.FlexibleLocalDateDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

@Schema(description = "用户 App - 购物车结算 Request VO")
@Data
public class AppCartSettlementReqVO {

    @Schema(description = "购物车项ID列表", requiredMode = Schema.RequiredMode.REQUIRED, example = "[1024, 2048]")
    @NotEmpty(message = "购物车项ID列表不能为空")
    private List<Long> cartIds;

    @Schema(description = "优惠券ID", example = "1024")
    private Long couponId;

    @Schema(description = "餐段 1午餐/2晚餐", example = "1")
    private Integer timeSlot;

    @Schema(description = "送餐日期。推荐 yyyy-MM-dd；兼容「2026-10-22 晚餐」", example = "2026-10-06")
    @JsonDeserialize(using = FlexibleLocalDateDeserializer.class)
    private java.time.LocalDate expectedDate;

    @Schema(description = "备注", example = "统一要求微辣")
    private String remark;

}