package cn.iocoder.yudao.module.takeout.dal.dataobject.weekmenu;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.util.List;
import java.util.Map;

@TableName(value = "takeout_week_menu", autoResultMap = true)
@KeySequence("takeout_week_menu_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeekMenuDO extends BaseDO {

    @TableId
    private Long id;

    private Long merchantId;

    private Integer dayOfWeek;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> menuList;

    private Integer status;

}
