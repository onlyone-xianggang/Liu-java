package cn.iocoder.yudao.module.takeout.dal.dataobject.coupon;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

@TableName("takeout_coupon_template")
@KeySequence("takeout_coupon_template_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponTemplateDO extends BaseDO {

    @TableId
    private Long id;
    private Long merchantId;
    private String name;
    private String description;
    /** 1折扣券/2满减券/3礼品券 */
    private Integer type;
    private Integer value;
    private Integer minAmount;
    private Integer maxAmount;
    private Integer validDays;
    private Integer totalCount;
    private Integer receivedCount;
    private Integer usedCount;
    private Integer maxReceiveCount;
    private Integer applicableScope;
    private String code;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;

}
