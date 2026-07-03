package cn.iocoder.yudao.module.takeout.dal.dataobject.inventory;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.*;

import java.time.LocalDate;

/**
 * 菜品库存管理 DO
 *
 * @author 芋道源码
 */
@TableName("takeout_dish_inventory")
@KeySequence("takeout_dish_inventory_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DishInventoryDO extends BaseDO {

    /**
     * 库存ID
     */
    @TableId
    private Long id;

    /**
     * 关联商家ID
     */
    private Long merchantId;

    /**
     * 关联菜品ID
     */
    private Long dishId;

    /**
     * 取餐点ID（null表示所有取餐点共享）
     */
    private Long deliveryPointId;

    /**
     * 库存日期
     */
    private LocalDate inventoryDate;

    /**
     * 时段分类（1午餐/2晚餐）
     */
    private Integer timeSlot;

    /**
     * 总库存量
     */
    private Integer totalStock;

    /**
     * 剩余库存
     */
    private Integer remainingStock;

    /**
     * 预扣库存
     */
    private Integer reservedStock;

    /**
     * 乐观锁版本
     */
    @Version
    private Integer version;

}