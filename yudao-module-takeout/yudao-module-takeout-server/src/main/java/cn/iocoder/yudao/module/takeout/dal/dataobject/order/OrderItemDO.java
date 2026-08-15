package cn.iocoder.yudao.module.takeout.dal.dataobject.order;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("takeout_order_item")
@KeySequence("takeout_order_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemDO extends BaseDO {

    @TableId
    private Long id;

    private Long orderId;

    private Long lunchBoxId;

    private Long dishId;

    private Integer productType;

    private String dishName;

    private String dishImg;

    private Integer price;

    private Integer quantity;

    private Integer subtotal;

    private String specification;

    private Long merchantCuisineId;

}
