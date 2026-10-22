package cn.iocoder.yudao.module.takeout.controller.app.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "用户 App - 订单结算信息 Response VO")
@Data
public class AppOrderSettlementRespVO {

    @Schema(description = "商家ID", example = "1024")
    private Long merchantId;

    @Schema(description = "商家名称", example = "川味餐厅")
    private String merchantName;

    @Schema(description = "餐段 1午餐/2晚餐", example = "1")
    private Integer timeSlot;

    @Schema(description = "送餐日期", example = "2026-10-06")
    private LocalDate expectedDate;

    @Schema(description = "优惠券抵扣（分）；顶层含券+积分合计时请以 price.couponPrice / price.pointPrice 为准", example = "0")
    private Integer couponPrice;

    @Schema(description = "积分抵扣（分）", example = "100")
    private Integer pointPrice;

    @Schema(description = "商品总价（分）", example = "5600")
    private Integer totalPrice;

    @Schema(description = "配送费（分），快餐默认 0", example = "0")
    private Integer deliveryPrice;

    @Schema(description = "应付金额（分）——选择优惠券或积分后应读此字段刷新付款金额", example = "5600")
    private Integer payPrice;

    @Schema(description = "送餐/取餐地址文本", example = "A栋大堂门口左侧")
    private String deliveryAddress;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "商家信息")
    private MerchantInfo merchant;

    @Schema(description = "取餐点信息")
    private DeliveryPointInfo deliveryPoint;

    @Schema(description = "商品项数组", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<ItemInfo> items;

    @Schema(description = "费用信息", requiredMode = Schema.RequiredMode.REQUIRED)
    private PriceInfo price;

    @Schema(description = "可用优惠券")
    private List<CouponInfo> availableCoupons;

    @Schema(description = "积分信息")
    private PointInfo pointInfo;

    @Schema(description = "预计取餐时间")
    private String estimatedPickupTime;

    /**
     * 设置商品原价（总）
     */
    public void setTotalPrice(Integer totalPrice) {
        this.totalPrice = totalPrice;
        if (this.price == null) {
            this.price = new PriceInfo();
        }
        this.price.setTotalPrice(totalPrice);
    }

    /**
     * 设置优惠金额（总）
     */
    public void setDiscountPrice(Integer discountPrice) {
        if (this.price == null) {
            this.price = new PriceInfo();
        }
        this.price.setDiscountPrice(discountPrice);
    }

    /**
     * 设置配送费
     */
    public void setDeliveryPrice(Integer deliveryPrice) {
        this.deliveryPrice = deliveryPrice;
        if (this.price == null) {
            this.price = new PriceInfo();
        }
        this.price.setDeliveryPrice(deliveryPrice);
    }

    /**
     * 设置应付金额（总）
     */
    public void setPayPrice(Integer payPrice) {
        this.payPrice = payPrice;
        if (this.price == null) {
            this.price = new PriceInfo();
        }
        this.price.setPayPrice(payPrice);
    }

    @Schema(description = "商家信息")
    @Data
    public static class MerchantInfo {

        @Schema(description = "商家ID", example = "1024")
        private Long id;

        @Schema(description = "商家名称", example = "川味餐厅")
        private String name;

        @Schema(description = "联系电话", example = "010-12345678")
        private String contactPhone;

        @Schema(description = "营业状态", example = "1")
        private Integer businessStatus;

    }

    @Schema(description = "取餐点信息")
    @Data
    public static class DeliveryPointInfo {

        @Schema(description = "取餐点ID", example = "1")
        private Long id;

        @Schema(description = "取餐点名称", example = "总部大楼")
        private String pointName;

        @Schema(description = "详细地址", example = "北京市海淀区中关村大街1号")
        private String addressDetail;

        @Schema(description = "营业时间", example = "11:40~12:30,17:50~18:20")
        private String openHours;

        @Schema(description = "联系电话", example = "010-87654321")
        private String contactPhone;

    }

    @Schema(description = "商品项信息")
    @Data
    public static class ItemInfo {

        @Schema(description = "菜品ID", example = "2048")
        private Long dishId;

        @Schema(description = "菜品名称", example = "宫保鸡丁")
        private String dishName;

        @Schema(description = "封面图片", example = "https://www.iocoder.cn/dish.jpg")
        private String coverImage;

        @Schema(description = "单价（分）", example = "2800")
        private Integer price;

        @Schema(description = "购买数量", example = "2")
        private Integer count;

        @Schema(description = "小计（分）", example = "5600")
        private Integer subtotal;

        @Schema(description = "规格类型", example = "standard")
        private String specType;

        @Schema(description = "规格名称", example = "标准份")
        private String specName;

        @Schema(description = "库存状态", example = "true")
        private Boolean inStock;

        @Schema(description = "备注", example = "不要辣椒")
        private String remark;

    }

    @Schema(description = "费用信息")
    @Data
    public static class PriceInfo {

        @Schema(description = "商品原价（总）", requiredMode = Schema.RequiredMode.REQUIRED, example = "5600")
        private Integer totalPrice;

        @Schema(description = "菜品合计（分）", example = "5500")
        private Integer dishAmount;

        @Schema(description = "餐盒费（分）", example = "100")
        private Integer lunchBoxPrice;

        @Schema(description = "餐盒名称", example = "标准盒 500g")
        private String lunchBoxName;

        @Schema(description = "优惠金额（总）", example = "300")
        private Integer discountPrice;

        @Schema(description = "配送费", example = "200")
        private Integer deliveryPrice;

        @Schema(description = "优惠券减免", example = "500")
        private Integer couponPrice;

        @Schema(description = "积分抵扣", example = "300")
        private Integer pointPrice;

        @Schema(description = "应付金额（总）", requiredMode = Schema.RequiredMode.REQUIRED, example = "5000")
        private Integer payPrice;

    }

    @Schema(description = "积分抵扣信息")
    @Data
    public static class PointInfo {

        @Schema(description = "当前积分余额", example = "120")
        private Integer balance;

        @Schema(description = "本单最多可用积分", example = "50")
        private Integer maxUsePoints;

        @Schema(description = "1积分抵扣金额（分）", example = "1")
        private Integer unitPrice;

        @Schema(description = "是否开启积分抵扣", example = "true")
        private Boolean enabled;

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
