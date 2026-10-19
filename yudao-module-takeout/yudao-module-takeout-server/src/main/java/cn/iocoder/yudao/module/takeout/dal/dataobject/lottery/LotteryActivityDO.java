package cn.iocoder.yudao.module.takeout.dal.dataobject.lottery;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 抽奖活动 DO
 *
 * @author 芋道源码
 */
@TableName(value = "takeout_lottery_activity", autoResultMap = true)
@KeySequence("takeout_lottery_activity_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LotteryActivityDO extends BaseDO {

    /**
     * 活动ID
     */
    @TableId
    private Long id;
    /**
     * 关联商家ID（null表示平台活动）
     */
    private Long merchantId;
    /**
     * 活动标题
     */
    private String title;
    /**
     * 活动描述
     */
    private String description;
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    /**
     * 奖品配置（JSON格式）
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<PrizeConfigDTO> prizeConfig;
    /**
     * 每日免费次数
     */
    private Integer dailyFreeCount;
    /**
     * 观看广告奖励次数
     */
    private Integer adRewardCount;
    /**
     * 付费抽奖单价（分，0=未开启）
     */
    private Integer paidLotteryPrice;
    /**
     * 每日付费抽奖次数上限（0=不限制，仍需校验支付）
     */
    private Integer dailyPaidCount;
    /**
     * 活动状态（0禁用/1启用/2过期）
     */
    private Integer status;

}