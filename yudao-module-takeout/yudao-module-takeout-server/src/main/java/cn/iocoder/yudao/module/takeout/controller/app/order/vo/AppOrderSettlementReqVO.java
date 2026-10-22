package cn.iocoder.yudao.module.takeout.controller.app.order.vo;

import cn.iocoder.yudao.module.takeout.framework.jackson.EmptyStringToNullIntegerDeserializer;
import cn.iocoder.yudao.module.takeout.framework.jackson.FlexibleLocalDateDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "用户 App - 订单结算 Request VO")
@Data
public class AppOrderSettlementReqVO {

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "餐盒ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12")
    @NotNull(message = "请先选择餐盒")
    private Long lunchBoxId;

    @Schema(description = "取餐点ID", example = "1")
    private Long deliveryPointId;

    @Schema(description = "送餐/取餐地址文本。有值时优先落库为订单地址快照", example = "A栋大堂门口左侧")
    private String deliveryAddress;

    @Schema(description = "商品项数组", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "商品不能为空")
    @Valid
    private List<Item> items;

    @Schema(description = "餐段类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "餐段类型不能为空")
    private Integer mealType;

    @Schema(description = "期望取餐日期。推荐 yyyy-MM-dd；兼容「2026-10-22 晚餐」等展示文案（只取日期，餐次用 mealType）",
            requiredMode = Schema.RequiredMode.REQUIRED, example = "2025-01-15")
    @NotNull(message = "期望取餐日期不能为空")
    @JsonDeserialize(using = FlexibleLocalDateDeserializer.class)
    private LocalDate expectedDate;

    @Schema(description = "优惠券ID", example = "1024")
    private Long couponId;

    @Schema(description = "使用积分数；空字符串按未使用处理", example = "100")
    @JsonDeserialize(using = EmptyStringToNullIntegerDeserializer.class)
    private Integer usePoints;

    @Schema(description = "备注", example = "微辣，不要香菜")
    private String notes;

    @Schema(description = "商品项")
    @Data
    @Valid
    public static class Item {

        @Schema(description = "菜品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
        @NotNull(message = "菜品ID不能为空")
        private Long dishId;

        @Schema(description = "购买数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
        @NotNull(message = "购买数量不能为空")
        private Integer count;

        @Schema(description = "菜品单价（分）。服务端会按 dishId+specType 重算并回写，勿传小计；传错不影响应付金额",
                requiredMode = Schema.RequiredMode.REQUIRED, example = "2800")
        @NotNull(message = "菜品价格不能为空")
        private Integer price;

        @Schema(description = "规格类型：frame/small/standard/beverage；空字符串与购物车一致，优先一格价",
                example = "frame")
        private String specType;

        @Schema(description = "备注", example = "不要辣椒")
        private String remark;

    }

}