package cn.iocoder.yudao.module.takeout.controller.admin.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderItemDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 外卖订单 Response VO")
@Data
@ExcelIgnoreUnannotated
public class OrderRespVO {

    @Schema(description = "订单ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("订单ID")
    private Long id;

    @Schema(description = "订单号", requiredMode = Schema.RequiredMode.REQUIRED, example = "T202501010001")
    @ExcelProperty("订单号")
    private String orderNo;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("商家ID")
    private Long merchantId;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @ExcelProperty("用户ID")
    private Long userId;

    @Schema(description = "取餐点ID", example = "3072")
    @ExcelProperty("取餐点ID")
    private Long deliveryPointId;

    @Schema(description = "取餐点名称", example = "总部大楼")
    @ExcelProperty("取餐点名称")
    private String deliveryPointName;

    @Schema(description = "取餐地址", example = "总部大楼 北京市海淀区")
    @ExcelProperty("取餐地址")
    private String pickupAddress;

    @Schema(description = "取餐码", example = "123456")
    @ExcelProperty("取餐码")
    private String pickupCode;

    @Schema(description = "使用积分数", example = "100")
    @ExcelProperty("使用积分")
    private Integer usedPoints;

    @Schema(description = "餐段类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("餐段类型")
    private Integer mealType;

    @Schema(description = "期望取餐日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2025-01-01")
    @ExcelProperty("期望取餐日期")
    private LocalDate expectedDate;

    @Schema(description = "商品清单", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<OrderItemDTO> items;

    @Schema(description = "原始金额", requiredMode = Schema.RequiredMode.REQUIRED, example = "10000")
    @ExcelProperty("原始金额(分)")
    private Integer originalAmount;

    @Schema(description = "优惠金额", example = "1000")
    @ExcelProperty("优惠金额(分)")
    private Integer discountAmount;

    @Schema(description = "实付金额", requiredMode = Schema.RequiredMode.REQUIRED, example = "9000")
    @ExcelProperty("实付金额(分)")
    private Integer totalAmount;

    @Schema(description = "优惠券ID", example = "4096")
    private Long couponId;

    @Schema(description = "优惠券名称", example = "8折优惠券")
    @ExcelProperty("优惠券名称")
    private String couponName;

    @Schema(description = "订单备注", example = "少放辣椒")
    @ExcelProperty("订单备注")
    private String notes;

    @Schema(description = "订单状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("订单状态")
    private Integer status;

    @Schema(description = "订单状态名称", example = "待取餐")
    @ExcelProperty("状态名称")
    private String statusName;

    @Schema(description = "支付订单编号", example = "5120")
    private Long payOrderId;

    @Schema(description = "支付时间")
    @ExcelProperty("支付时间")
    private LocalDateTime paymentTime;

    @Schema(description = "商家接单时间")
    @ExcelProperty("接单时间")
    private LocalDateTime acceptedTime;

    @Schema(description = "开始制作时间")
    @ExcelProperty("制作时间")
    private LocalDateTime preparingTime;

    @Schema(description = "制作完成时间")
    @ExcelProperty("完成时间")
    private LocalDateTime readyTime;

    @Schema(description = "送达时间")
    @ExcelProperty("送达时间")
    private LocalDateTime deliveredTime;

    @Schema(description = "订单完成时间")
    @ExcelProperty("完结时间")
    private LocalDateTime completedTime;

    @Schema(description = "取消时间")
    @ExcelProperty("取消时间")
    private LocalDateTime canceledTime;

    @Schema(description = "取消原因", example = "用户取消")
    @ExcelProperty("取消原因")
    private String cancelReason;

    @Schema(description = "自动取消时间")
    private LocalDateTime autoCancelTime;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("更新时间")
    private LocalDateTime updateTime;

}