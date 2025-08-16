package cn.iocoder.yudao.module.takeout.dal.dataobject.category;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 分类 DO
 *
 * @author 芋道源码
 */
@TableName("takeout_category")
@KeySequence("takeout_category_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDO extends BaseDO {

    /**
     * 分类ID
     */
    @TableId
    private Long id;

    /**
     * 分类名称
     */
    private String name;

    /**
     * 分类图片URL
     */
    private String imageUrl;

    /**
     * 分类描述
     */
    private String description;

    /**
     * 状态（1启用/0禁用）
     */
    private Integer status;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 是否热门
     */
    private Boolean popular;
}
