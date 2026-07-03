package cn.iocoder.yudao.module.takeout.dal.dataobject.apply;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.util.List;

/**
 * 订单餐损赔付申请 DO
 */
@TableName(value = "takeout_order_damage_claim", autoResultMap = true)
@KeySequence("takeout_order_damage_claim_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDamageClaimDO extends BaseDO {

    @TableId
    private Long id;

    private Long orderId;

    private Long userId;

    private Long merchantId;

    private String description;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> imageUrls;

    private Integer claimAmount;

    /** 0待审核/1已赔付/2已拒绝 */
    private Integer status;

    private String auditRemark;

    private Long refundId;

}
