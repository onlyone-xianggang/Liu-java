package cn.iocoder.yudao.module.takeout.dal.dataobject.lottery;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * 用户每日抽奖次数统计 DO
 *
 * @author 芋道源码
 */
@TableName("takeout_user_lottery_count")
@KeySequence("takeout_user_lottery_count_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLotteryCountDO extends BaseDO {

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
     * 抽奖日期
     */
    private LocalDate lotteryDate;
    /**
     * 免费抽奖次数
     */
    private Integer freeCount;
    /**
     * 广告奖励次数（语义：今日通过看广告已获得的抽奖机会数，非已抽次数）
     */
    private Integer adCount;
    /**
     * 付费抽奖次数（已禁用付费抽奖，字段保留兼容）
     */
    private Integer paidCount;

}