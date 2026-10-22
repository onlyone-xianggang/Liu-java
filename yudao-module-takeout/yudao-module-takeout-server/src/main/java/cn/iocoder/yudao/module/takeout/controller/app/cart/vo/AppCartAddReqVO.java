package cn.iocoder.yudao.module.takeout.controller.app.cart.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Schema(description = "用户 App - 购物车添加商品 Request VO")
@Data
public class AppCartAddReqVO {

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "餐盒ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12")
    @NotNull(message = "请先选择餐盒")
    private Long lunchBoxId;

    @Schema(description = "菜品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "菜品ID不能为空")
    private Long dishId;

    @Schema(description = "商品数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "商品数量不能为空")
    @Min(value = 1, message = "商品数量必须大于等于 1")
    private Integer count;

    @Schema(description = "一格价/饮品价（分）。与菜单 framePrice 同一字段", example = "2800")
    private Integer framePrice;

    @Schema(description = "商品价格（分），兼容旧客户端，请改用 framePrice", example = "2800")
    private Integer price;

    @Schema(description = "规格类型", example = "standard")
    private String specType;

    @Schema(description = "时段（1午餐/2晚餐）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "时段不能为空")
    private Integer timeSlot;

    @Schema(description = "期望取餐日期。推荐 yyyy-MM-dd；兼容「2026-10-22 晚餐」",
            requiredMode = Schema.RequiredMode.REQUIRED, example = "2025-01-15")
    @NotNull(message = "期望取餐日期不能为空")
    @com.fasterxml.jackson.databind.annotation.JsonDeserialize(
            using = cn.iocoder.yudao.module.takeout.framework.jackson.FlexibleLocalDateDeserializer.class)
    private LocalDate expectedDate;

    @Schema(description = "备注", example = "不要辣椒")
    private String remark;

}