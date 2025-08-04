package cn.iocoder.yudao.module.takeout.dal.dataobject.announcement;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 商家公告 DO
 *
 * @author 芋道源码
 */
@TableName("takeout_merchant_announcement")
@KeySequence("takeout_merchant_announcement_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantAnnouncementDO extends BaseDO {

    /**
     * 公告ID
     */
    @TableId
    private Long id;
    /**
     * 关联商家ID
     */
    private Long merchantId;
    /**
     * 公告标题
     */
    private String title;
    /**
     * 公告内容（支持富文本）
     */
    private String content;
    /**
     * 公告图片URL
     */
    private String imageUrl;
    /**
     * 状态（0禁用/1启用）
     */
    private Integer status;
    /**
     * 排序序号
     */
    private Integer sortOrder;

}