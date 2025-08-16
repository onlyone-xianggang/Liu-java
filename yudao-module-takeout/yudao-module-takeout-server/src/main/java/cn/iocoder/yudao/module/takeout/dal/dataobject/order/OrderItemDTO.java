package cn.iocoder.yudao.module.takeout.dal.dataobject.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 订单商品项 DTO
 *
 * @author 芋道源码
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemDTO {

    /**
     * 菜品ID
     */
    private Long dishId;

    /**
     * 菜品名称
     */
    private String dishName;

    /**
     * 菜品封面图
     */
    private String dishImage;

    /**
     * 菜品类型（1普通菜品/2饮品）
     */
    private Integer dishType;

    /**
     * 价格类型（菜品：1一格/2小份/3标准，饮品：4饮品）
     */
    private Integer priceType;

    /**
     * 单价（分）
     */
    private Integer unitPrice;

    /**
     * 数量
     */
    private Integer quantity;

    /**
     * 小计金额（分）
     */
    private Integer subtotal;

    /**
     * 规格说明（饮品专用）
     */
    private String specification;

}
