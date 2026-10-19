package cn.iocoder.yudao.module.takeout.controller.app.cart.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Schema(description = "用户 App - 购物车商品 Response VO")
@Data
public class AppCartRespVO {

    @Schema(description = "购物车项ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long merchantId;

    @Schema(description = "餐盒ID", example = "12")
    private Long lunchBoxId;

    @Schema(description = "菜品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    private Long dishId;

    @Schema(description = "菜品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "宫保鸡丁")
    private String dishName;

    @Schema(description = "封面图片", example = "https://www.iocoder.cn/dish.jpg")
    private String coverImage;

    @Schema(description = "商品数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer count;

    @Schema(description = "一格价/饮品价（分）", example = "2800")
    private Integer framePrice;

    @Schema(description = "商品价格（分），与 framePrice 相同，兼容旧客户端", example = "2800")
    private Integer price;

    @Schema(description = "小计（分）", example = "5600")
    private Integer subtotal;

    @Schema(description = "规格类型", example = "standard")
    private String specType;

    @Schema(description = "规格名称", example = "标准份")
    private String specName;

    @Schema(description = "时段（1午餐/2晚餐）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer timeSlot;

    @Schema(description = "时段名称", example = "午餐")
    private String timeSlotName;

    @Schema(description = "期望取餐日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2025-01-15")
    private LocalDate expectedDate;

    @Schema(description = "备注", example = "不要辣椒")
    private String remark;

    @Schema(description = "是否选中", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean selected;

    @Schema(description = "是否有库存", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean inStock;

    @Schema(description = "库存不足原因", example = "当日库存已售完")
    private String stockMessage;

    // ========== 扩展方法 ==========

    public Integer getSubtotal() {
        if (subtotal != null) {
            return subtotal;
        }
        return price != null && count != null ? price * count : 0;
    }

    public String getSpecName() {
        if (specName != null) {
            return specName;
        }
        if (specType != null) {
            return switch (specType) {
                case "frame" -> "一格";
                case "small" -> "小份";
                case "standard" -> "标准份";
                case "beverage" -> "饮品";
                default -> "默认";
            };
        }
        return "默认";
    }

    public String getTimeSlotName() {
        if (timeSlotName != null) {
            return timeSlotName;
        }
        if (timeSlot != null) {
            return switch (timeSlot) {
                case 1 -> "午餐";
                case 2 -> "晚餐";
                default -> "未知";
            };
        }
        return "未知";
    }

}