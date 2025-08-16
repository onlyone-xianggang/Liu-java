package cn.iocoder.yudao.module.takeout.dal.dataobject.dish;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 外卖菜品点赞记录 DO
 *
 * @author 芋道源码
 */
@TableName("takeout_dish_like")
@KeySequence("takeout_dish_like_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DishLikeDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;

    /**
     * 菜品ID
     */
    private Long dishId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 操作类型（1点赞/2踩）
     */
    private Integer likeType;

    /**
     * 用户评分（1.0-5.0分）
     */
    private BigDecimal rating;

    /**
     * 评价内容
     */
    private String comment;
}
