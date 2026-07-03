package cn.iocoder.yudao.module.takeout.dal.dataobject.config;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("takeout_config")
@KeySequence("takeout_config_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TakeoutConfigDO extends BaseDO {

    @TableId
    private Long id;

    private Long merchantId;

    private String configKey;

    private String configValue;

    private Integer type;

    private Integer status;

}
