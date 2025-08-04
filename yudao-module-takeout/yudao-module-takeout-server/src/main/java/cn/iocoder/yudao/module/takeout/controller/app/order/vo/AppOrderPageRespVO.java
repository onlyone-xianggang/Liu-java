package cn.iocoder.yudao.module.takeout.controller.app.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "用户 App - 订单分页项 Response VO")
@Data
public class AppOrderPageRespVO {

    @Schema(description = "订单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "订单流水号", requiredMode = Schema.RequiredMode.REQUIRED, example = "TO2025011512345678")
    private String orderNo;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long merchantId;

    @Schema(description = "商家名称", example = "川味餐厅")
    private String merchantName;

    @Schema(description = "餐段类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer mealType;

    @Schema(description = "期望取餐日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2025-01-15")
    private LocalDate expectedDate;

    @Schema(description = "订单状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "订单状态名称", example = "已支付")
    private String statusName;

    @Schema(description = "商品数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "3")
    private Integer productCount;

    @Schema(description = "应付金额（分）", requiredMode = Schema.RequiredMode.REQUIRED, example = "5000")
    private Integer payPrice;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "支付时间")
    private LocalDateTime paymentTime;

    @Schema(description = "完成时间")
    private LocalDateTime completedTime;

    @Schema(description = "商品列表（前3个）")
    private List<OrderItemInfo> items;

    @Schema(description = "商品项信息")
    @Data
    public static class OrderItemInfo {

        @Schema(description = "菜品ID", example = "2048")
        private Long dishId;

        @Schema(description = "菜品名称", example = "宫保鸡丁")
        private String dishName;

        @Schema(description = "封面图片", example = "https://www.iocoder.cn/dish.jpg")
        private String coverImage;

        @Schema(description = "购买数量", example = "2")
        private Integer count;

        @Schema(description = "单价（分）", example = "2800")
        private Integer price;

    }

}