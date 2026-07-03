package cn.iocoder.yudao.module.takeout.dal.dataobject.coupon;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("takeout_user_coupon")
@KeySequence("takeout_user_coupon_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCouponDO extends BaseDO {

    @TableId
    private Long id;
    private Long userId;
    private Long templateId;
    private Long merchantId;
    private String name;
    private String description;
    private Integer type;
    private Integer value;
    private Integer minAmount;
    private Integer maxAmount;
    /** 1未使用/2已使用/3已过期 */
    private Integer status;
    private LocalDate startDate;
    private LocalDate expireDate;
    private LocalDateTime usedTime;
    private Long usedOrderId;

}
