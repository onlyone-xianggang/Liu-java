package cn.iocoder.yudao.module.takeout.dal.dataobject.ingredient;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * 每日食材展示 DO
 */
@TableName("takeout_ingredient")
@KeySequence("takeout_ingredient_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IngredientDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 关联商家ID
     */
    private Long merchantId;

    /**
     * 图片URL
     */
    private String imageUrl;

    /**
     * 文字说明
     */
    private String description;

    /**
     * 拍摄日期（默认当日）
     */
    private LocalDate photoDate;

    /**
     * 状态（0禁用/1启用）
     */
    private Integer status;

    /**
     * 排序序号
     */
    private Integer sortOrder;

}
