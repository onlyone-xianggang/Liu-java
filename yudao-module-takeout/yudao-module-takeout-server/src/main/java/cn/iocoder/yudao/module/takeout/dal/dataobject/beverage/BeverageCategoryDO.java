package cn.iocoder.yudao.module.takeout.dal.dataobject.beverage;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 饮品分类字典 DO
 *
 * @author 芋道源码
 */
@TableName("takeout_beverage_category")
@KeySequence("takeout_beverage_category_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BeverageCategoryDO extends BaseDO {

    /**
     * 饮品分类ID
     */
    @TableId
    private Long id;

    /**
     * 饮品名称
     */
    private String name;

    /**
     * 可选规格数组（JSON格式）
     */
    private String specifications;

    /**
     * 排序序号
     */
    private Integer sortOrder;

    /**
     * 状态（0禁用/1启用）
     */
    private Integer status;

}