package cn.iocoder.yudao.module.takeout.dal.dataobject.apply;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 临时配餐地点申请 DO
 */
@TableName("takeout_delivery_location_apply")
@KeySequence("takeout_delivery_location_apply_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryLocationApplyDO extends BaseDO {

    @TableId
    private Long id;

    private Long merchantId;

    private Long userId;

    private String locationName;

    private String addressDetail;

    private String contactName;

    private String contactPhone;

    private LocalDate expectedDate;

    private Integer mealType;

    private Integer portionCount;

    private String mealStandard;

    private String remark;

    /** 0待审核/1已通过/2已拒绝 */
    private Integer status;

    private String auditRemark;

    private LocalDateTime auditTime;

}
