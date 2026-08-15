package cn.iocoder.yudao.module.takeout.dal.dataobject.cart;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("takeout_cart")
@KeySequence("takeout_cart_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartDO extends BaseDO {

    @TableId
    private Long id;

    private Long userId;

    private Long merchantId;

    private Long lunchBoxId;

    private Long dishId;

    private Integer quantity;

    private String specification;

    private Integer selected;

}
