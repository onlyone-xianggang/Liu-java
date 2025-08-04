package cn.iocoder.yudao.module.takeout.dal.dataobject.schedule;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 商家特殊日期时间规则覆盖 DO
 *
 * @author 芋道源码
 */
@TableName("takeout_merchant_schedule_override")
@KeySequence("takeout_merchant_schedule_override_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantScheduleOverrideDO extends BaseDO {

    /**
     * 规则ID
     */
    @TableId
    private Long id;
    /**
     * 关联商家ID
     */
    private Long merchantId;
    /**
     * 特殊日期
     */
    private LocalDate ruleDate;
    /**
     * 餐段类型（1午餐/2晚餐）
     */
    private Integer mealType;
    /**
     * 提前预订天数
     */
    private Integer orderBeforeDays;
    /**
     * 开始接单时间
     */
    private LocalTime startTime;
    /**
     * 截止接单时间
     */
    private LocalTime endTime;
    /**
     * 出餐开始时间
     */
    private LocalTime openHours;
    /**
     * 最大接单量
     */
    private Integer maxOrders;
    /**
     * 状态（0禁用/1启用）
     */
    private Integer status;

}