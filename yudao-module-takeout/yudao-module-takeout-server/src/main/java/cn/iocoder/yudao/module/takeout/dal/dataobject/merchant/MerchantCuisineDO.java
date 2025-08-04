package cn.iocoder.yudao.module.takeout.dal.dataobject.merchant;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 商家菜系关联 DO
 *
 * @author 芋道源码
 */
@TableName("takeout_merchant_cuisine")
@KeySequence("takeout_merchant_cuisine_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantCuisineDO extends BaseDO {

    /**
     * 关联ID
     */
    @TableId
    private Long id;

    /**
     * 关联商家ID
     */
    private Long merchantId;

    /**
     * 菜系ID
     */
    private Long cuisineId;

    /**
     * 商家自定义菜系名称
     */
    private String name;

    /**
     * 封面图片URL
     */
    private String coverImage;

    /**
     * 排序序号
     */
    private Integer sortOrder;

    /**
     * 状态（0禁用/1启用）
     */
    private Integer status;

}