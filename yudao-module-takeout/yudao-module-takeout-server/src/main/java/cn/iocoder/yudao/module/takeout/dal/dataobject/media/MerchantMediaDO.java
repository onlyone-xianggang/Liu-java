package cn.iocoder.yudao.module.takeout.dal.dataobject.media;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 商家厨房多媒体 DO
 *
 * @author 芋道源码
 */
@TableName("takeout_merchant_media")
@KeySequence("takeout_merchant_media_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantMediaDO extends BaseDO {

    /**
     * 媒体ID
     */
    @TableId
    private Long id;

    /**
     * 关联商家ID
     */
    private Long merchantId;

    /**
     * 媒体类型（1图片/2视频/3直播）
     */
    private Integer mediaType;

    /**
     * 资源URL
     */
    private String mediaUrl;

    /**
     * 缩略图URL
     */
    private String thumbnailUrl;

    /**
     * 媒体标题
     */
    private String title;

    /**
     * 描述内容
     */
    private String description;

    /**
     * 排序序号
     */
    private Integer sortOrder;

    /**
     * 视频时长（秒）
     */
    private Integer duration;

    /**
     * 直播状态（0待开始/1直播中/2已结束）
     */
    private Integer liveStatus;

    /**
     * 直播计划开始时间
     */
    private LocalDateTime scheduledStart;

    /**
     * 直播计划结束时间
     */
    private LocalDateTime scheduledEnd;

    /**
     * 审核状态（0待审核/1已通过/2已拒绝）
     */
    private Integer status;

    // ========== 枚举定义 ==========

    /**
     * 媒体类型枚举
     */
    public static class MediaType {
        public static final Integer IMAGE = 1;    // 图片
        public static final Integer VIDEO = 2;    // 视频
        public static final Integer LIVE = 3;     // 直播
    }

    /**
     * 直播状态枚举
     */
    public static class LiveStatus {
        public static final Integer WAITING = 0;  // 待开始
        public static final Integer LIVE = 1;     // 直播中
        public static final Integer ENDED = 2;    // 已结束
    }

    /**
     * 审核状态枚举
     */
    public static class Status {
        public static final Integer PENDING = 0;  // 待审核
        public static final Integer APPROVED = 1; // 已通过
        public static final Integer REJECTED = 2; // 已拒绝
    }

}