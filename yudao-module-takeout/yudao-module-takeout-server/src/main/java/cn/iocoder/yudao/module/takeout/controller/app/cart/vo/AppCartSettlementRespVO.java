package cn.iocoder.yudao.module.takeout.controller.app.cart.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Schema(description = "用户 App - 购物车结算 Response VO")
@Data
public class AppCartSettlementRespVO {

    @Schema(description = "商家分组列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<MerchantGroup> merchantGroups;

    @Schema(description = "商品总价（分）", requiredMode = Schema.RequiredMode.REQUIRED, example = "8500")
    private Integer totalPrice;

    @Schema(description = "优惠金额（分）", example = "500")
    private Integer discountPrice;

    @Schema(description = "配送费（分）", example = "0")
    private Integer deliveryPrice;

    @Schema(description = "优惠券减免（分）", example = "1000")
    private Integer couponPrice;

    @Schema(description = "应付金额（分）", requiredMode = Schema.RequiredMode.REQUIRED, example = "7000")
    private Integer payPrice;

    @Schema(description = "可用优惠券列表")
    private List<CouponInfo> availableCoupons;

    @Schema(description = "商家分组")
    @Data
    public static class MerchantGroup {

        @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
        private Long merchantId;

        @Schema(description = "商家名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "川味餐厅")
        private String merchantName;

        @Schema(description = "商品列表", requiredMode = Schema.RequiredMode.REQUIRED)
        private List<CartItem> items;

        @Schema(description = "餐段 1午餐/2晚餐", example = "1")
        private Integer timeSlot;

        @Schema(description = "送餐日期", example = "2026-10-06")
        private LocalDate expectedDate;

        @Schema(description = "优惠券/积分/现金券抵扣（分）", example = "0")
        private Integer couponPrice;

        @Schema(description = "商品总价（分）", example = "5600")
        private Integer totalPrice;

        @Schema(description = "配送费（分），快餐默认 0", example = "0")
        private Integer deliveryPrice;

        @Schema(description = "应付金额（分）", example = "5600")
        private Integer payPrice;

        @Schema(description = "备注")
        private String remark;

        @Schema(description = "小计（分）", requiredMode = Schema.RequiredMode.REQUIRED, example = "5600")
        private Integer subtotal;

        @Schema(description = "配送方式", example = "自提")
        private String deliveryMethod;

        @Schema(description = "预计取餐时间", example = "2025-01-15 12:00")
        private String estimatedPickupTime;

    }

    @Schema(description = "购物车商品项")
    @Data
    public static class CartItem {

        @Schema(description = "购物车项ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
        private Long id;

        @Schema(description = "菜品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
        private Long dishId;

        @Schema(description = "菜品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "宫保鸡丁")
        private String dishName;

        @Schema(description = "封面图片", example = "https://www.iocoder.cn/dish.jpg")
        private String coverImage;

        @Schema(description = "商品价格（分）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2800")
        private Integer price;

        @Schema(description = "商品数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
        private Integer count;

        @Schema(description = "小计（分）", requiredMode = Schema.RequiredMode.REQUIRED, example = "5600")
        private Integer subtotal;

        @Schema(description = "规格类型", example = "standard")
        private String specType;

        @Schema(description = "规格名称", example = "标准份")
        private String specName;

        @Schema(description = "备注", example = "不要辣椒")
        private String remark;

        @Schema(description = "是否有库存", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
        private Boolean inStock;

    }

    @Schema(description = "优惠券信息")
    @Data
    public static class CouponInfo {

        @Schema(description = "优惠券ID", example = "1024")
        private Long id;

        @Schema(description = "优惠券名称", example = "新用户立减5元")
        private String name;

        @Schema(description = "优惠类型", example = "1")
        private Integer type;

        @Schema(description = "优惠金额（分）", example = "500")
        private Integer discountAmount;

        @Schema(description = "使用条件", example = "满30元可用")
        private String useCondition;

        @Schema(description = "是否可用", example = "true")
        private Boolean available;

        @Schema(description = "不可用原因", example = "订单金额不满足使用条件")
        private String unavailableReason;

    }

}