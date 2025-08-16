package cn.iocoder.yudao.module.takeout.dal.dataobject.merchant;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 商家展示图片 DO
 *
 * @author 芋道源码
 */
@TableName("takeout_merchant_display_image")
@KeySequence("takeout_merchant_display_image_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantDisplayImageDO extends BaseDO {

    /**
     * 图片ID
     */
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
     * 图片类型（1营业执照/2店铺环境/3其他证件）
     */
    private Integer imageType;

    /**
     * 图片描述
     */
    private String description;

    /**
     * 排序序号
     */
    private Integer sortOrder;

    /**
     * 状态（0禁用/1启用）
     */
    private Integer status;

}
