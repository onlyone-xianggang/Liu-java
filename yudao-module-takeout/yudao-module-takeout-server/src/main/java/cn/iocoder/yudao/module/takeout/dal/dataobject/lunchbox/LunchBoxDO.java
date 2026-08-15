package cn.iocoder.yudao.module.takeout.dal.dataobject.lunchbox;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("takeout_lunch_box")
@KeySequence("takeout_lunch_box_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LunchBoxDO extends BaseDO {

    @TableId
    private Long id;
    private Long merchantId;
    private String name;
    private String img;
    private Integer capacity;
    private String tips;
    private Integer isMicrowave;
    private Integer price;
    private Integer status;
    private Integer sortOrder;

}
