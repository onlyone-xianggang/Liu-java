package cn.iocoder.yudao.module.takeout.controller.app.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "用户 App - 订单详情 Response VO")
@Data
public class AppOrderDetailRespVO {

    // ========== 基础信息 ==========

    @Schema(description = "订单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "订单流水号", requiredMode = Schema.RequiredMode.REQUIRED, example = "TO2025011512345678")
    private String orderNo;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long merchantId;

    @Schema(description = "商家名称", example = "川味餐厅")
    private String merchantName;

    @Schema(description = "商家电话", example = "010-12345678")
    private String merchantPhone;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    private Long userId;

    @Schema(description = "取餐点ID", example = "1")
    private Long deliveryPointId;

    @Schema(description = "取餐点名称", example = "总部大楼")
    private String deliveryPointName;

    @Schema(description = "取餐点地址", example = "北京市海淀区中关村大街1号")
    private String deliveryPointAddress;

    @Schema(description = "取餐点电话", example = "010-87654321")
    private String deliveryPointPhone;

    @Schema(description = "取餐地址快照", example = "总部大楼 北京市海淀区")
    private String pickupAddress;

    @Schema(description = "送餐/取餐地址（与 pickupAddress 同值，便于前端统一字段）", example = "A栋大堂门口左侧")
    private String deliveryAddress;

    @Schema(description = "取餐码", example = "123456")
    private String pickupCode;

    // ========== 订单信息 ==========

    @Schema(description = "餐段类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer mealType;

    @Schema(description = "餐段名称", example = "午餐")
    private String mealTypeName;

    @Schema(description = "期望取餐日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2025-01-15")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expectedDate;

    @Schema(description = "订单状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "订单状态名称", example = "已支付")
    private String statusName;

    @Schema(description = "用户备注", example = "请尽快制作，谢谢")
    private String notes;

    // ========== 价格信息 ==========

    @Schema(description = "原始金额（分）", requiredMode = Schema.RequiredMode.REQUIRED, example = "5600")
    private Integer originalAmount;

    @Schema(description = "优惠金额（分）", example = "300")
    private Integer discountAmount;

    @Schema(description = "实付金额（分）", requiredMode = Schema.RequiredMode.REQUIRED, example = "5000")
    private Integer totalAmount;

    @Schema(description = "配送费（分）", example = "200")
    private Integer deliveryFee;

    // ========== 优惠信息 ==========

    @Schema(description = "优惠券ID", example = "1024")
    private Long couponId;

    @Schema(description = "优惠券名称", example = "新用户立减5元")
    private String couponName;

    @Schema(description = "优惠券减免金额（分）", example = "500")
    private Integer couponAmount;

    // ========== 支付信息 ==========

    @Schema(description = "支付订单编号", example = "2048")
    private Long payOrderId;

    @Schema(description = "支付时间")
    private LocalDateTime paymentTime;

    // ========== 时间信息 ==========

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "商家接单时间")
    private LocalDateTime acceptedTime;

    @Schema(description = "开始制作时间")
    private LocalDateTime preparingTime;

    @Schema(description = "制作完成时间")
    private LocalDateTime readyTime;

    @Schema(description = "送达时间")
    private LocalDateTime deliveredTime;

    @Schema(description = "订单完成时间")
    private LocalDateTime completedTime;

    @Schema(description = "取消时间")
    private LocalDateTime canceledTime;

    @Schema(description = "取消原因")
    private String cancelReason;

    @Schema(description = "自动取消时间")
    private LocalDateTime autoCancelTime;

    // ========== 商品列表 ==========

    @Schema(description = "商品清单")
    private List<OrderItemDetail> items;

    @Schema(description = "用户评分", example = "4.5")
    private java.math.BigDecimal userRating;

    // ========== 打印预留（只读，对接方写入） ==========

    @Schema(description = "打印状态（0未推送/1已推送/2成功/3失败）", example = "0")
    private Integer printStatus;

    @Schema(description = "打印平台标识", example = "feie")
    private String printPlatform;

    @Schema(description = "外部打印单据号")
    private String printTicketNo;

    @Schema(description = "打印时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime printTime;

    @Schema(description = "打印失败原因")
    private String printErrorMsg;

    @Schema(description = "订单商品详情")
    @Data
    public static class OrderItemDetail {

        @Schema(description = "订单明细ID", example = "1024")
        private Long orderItemId;

        @Schema(description = "菜品ID", example = "2048")
        private Long dishId;

        @Schema(description = "菜品名称", example = "宫保鸡丁")
        private String dishName;

        @Schema(description = "封面图片", example = "https://www.iocoder.cn/dish.jpg")
        private String coverImage;

        @Schema(description = "菜品描述", example = "经典川菜，香辣下饭")
        private String description;

        @Schema(description = "购买数量", example = "2")
        private Integer count;

        @Schema(description = "单价（分）", example = "2800")
        private Integer price;

        @Schema(description = "小计（分）", example = "5600")
        private Integer subtotal;

        @Schema(description = "规格类型", example = "standard")
        private String specType;

        @Schema(description = "规格名称", example = "标准份")
        private String specName;

        @Schema(description = "备注", example = "不要辣椒")
        private String remark;

    }

}