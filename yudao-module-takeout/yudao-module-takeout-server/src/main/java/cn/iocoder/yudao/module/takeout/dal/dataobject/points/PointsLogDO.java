package cn.iocoder.yudao.module.takeout.dal.dataobject.points;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("takeout_points_log")
@KeySequence("takeout_points_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointsLogDO extends BaseDO {

    @TableId
    private Long id;
    private Long userId;
    /** 1获得/2使用 */
    private Integer type;
    private Integer points;
    private String source;
    private Long relatedOrderId;
    private Integer balance;
    private String remark;

}
