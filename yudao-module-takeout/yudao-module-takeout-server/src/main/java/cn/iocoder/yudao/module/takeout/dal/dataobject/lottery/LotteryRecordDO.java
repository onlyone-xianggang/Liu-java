package cn.iocoder.yudao.module.takeout.dal.dataobject.lottery;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 用户抽奖记录 DO
 *
 * @author 芋道源码
 */
@TableName(value = "takeout_lottery_record", autoResultMap = true)
@KeySequence("takeout_lottery_record_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LotteryRecordDO extends BaseDO {

    /**
     * 记录ID
     */
    @TableId
    private Long id;
    /**
     * 关联用户ID（关联system_users表）
     */
    private Long userId;
    /**
     * 关联活动ID
     */
    private Long activityId;
    /**
     * 抽奖类型（1免费/2广告奖励/3付费）
     */
    private Integer lotteryType;
    /**
     * 付费抽奖支付单ID
     */
    private Long payOrderId;
    /**
     * 奖品类型
     */
    private String prizeType;
    /**
     * 奖品名称
     */
    private String prizeName;
    /**
     * 奖品价值
     */
    private Integer prizeValue;
    /**
     * 奖品详情（JSON格式）
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> prizeDetail;
    /**
     * 是否中奖（0未中奖/1中奖）
     */
    private Integer isWinning;
    /**
     * 领取状态（0待领取/1已领取/2已过期）
     */
    private Integer status;
    /**
     * 领取时间
     */
    private LocalDateTime claimedTime;

}