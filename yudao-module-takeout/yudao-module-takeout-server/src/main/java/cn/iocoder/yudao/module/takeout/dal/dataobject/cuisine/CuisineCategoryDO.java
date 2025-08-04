package cn.iocoder.yudao.module.takeout.dal.dataobject.cuisine;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 菜系字典 DO
 *
 * @author 芋道源码
 */
@TableName("takeout_cuisine_category")
@KeySequence("takeout_cuisine_category_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CuisineCategoryDO extends BaseDO {

    /**
     * 菜系ID
     */
    @TableId
    private Long id;

    /**
     * 菜系名称
     */
    private String name;

    /**
     * 图标URL
     */
    private String iconUrl;

    /**
     * 排序序号
     */
    private Integer sortOrder;

    /**
     * 状态（0禁用/1启用）
     */
    private Integer status;

}