package cn.iocoder.yudao.module.takeout.dal.mysql.inventory;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.admin.inventory.vo.DishInventoryPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.inventory.DishInventoryDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;

/**
 * 菜品库存管理 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface DishInventoryMapper extends BaseMapperX<DishInventoryDO> {

    default PageResult<DishInventoryDO> selectPage(DishInventoryPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DishInventoryDO>()
                .eqIfPresent(DishInventoryDO::getMerchantId, reqVO.getMerchantId())
                .eqIfPresent(DishInventoryDO::getDishId, reqVO.getDishId())
                .eqIfPresent(DishInventoryDO::getDeliveryPointId, reqVO.getDeliveryPointId())
                .eqIfPresent(DishInventoryDO::getInventoryDate, reqVO.getInventoryDate())
                .eqIfPresent(DishInventoryDO::getTimeSlot, reqVO.getTimeSlot())
                .betweenIfPresent(DishInventoryDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(DishInventoryDO::getInventoryDate)
                .orderByAsc(DishInventoryDO::getTimeSlot)
                .orderByDesc(DishInventoryDO::getId));
    }

    default DishInventoryDO selectByUniqueKey(Long merchantId, Long dishId, Long deliveryPointId,
                                             LocalDate inventoryDate, Integer timeSlot) {
        LambdaQueryWrapperX<DishInventoryDO> wrapper = new LambdaQueryWrapperX<DishInventoryDO>()
                .eq(DishInventoryDO::getMerchantId, merchantId)
                .eq(DishInventoryDO::getDishId, dishId)
                .eq(DishInventoryDO::getInventoryDate, inventoryDate)
                .eq(DishInventoryDO::getTimeSlot, timeSlot);
        if (deliveryPointId != null) {
            wrapper.eq(DishInventoryDO::getDeliveryPointId, deliveryPointId);
        } else {
            wrapper.isNull(DishInventoryDO::getDeliveryPointId);
        }
        wrapper.last("ORDER BY id ASC LIMIT 1");
        return selectOne(wrapper);
    }

    default List<DishInventoryDO> selectListByMerchantAndDate(Long merchantId, LocalDate inventoryDate) {
        return selectList(new LambdaQueryWrapperX<DishInventoryDO>()
                .eq(DishInventoryDO::getMerchantId, merchantId)
                .eq(DishInventoryDO::getInventoryDate, inventoryDate)
                .gt(DishInventoryDO::getRemainingStock, 0)
                .orderByAsc(DishInventoryDO::getTimeSlot)
                .orderByDesc(DishInventoryDO::getRemainingStock));
    }

    default List<DishInventoryDO> selectListByDishAndDateRange(Long dishId, LocalDate startDate, LocalDate endDate) {
        return selectList(new LambdaQueryWrapperX<DishInventoryDO>()
                .eq(DishInventoryDO::getDishId, dishId)
                .between(DishInventoryDO::getInventoryDate, startDate, endDate)
                .orderByAsc(DishInventoryDO::getInventoryDate)
                .orderByAsc(DishInventoryDO::getTimeSlot));
    }

    default List<DishInventoryDO> selectLowStockList(Long merchantId, Integer threshold) {
        return selectList(new LambdaQueryWrapperX<DishInventoryDO>()
                .eq(DishInventoryDO::getMerchantId, merchantId)
                .ge(DishInventoryDO::getInventoryDate, LocalDate.now())
                .le(DishInventoryDO::getRemainingStock, threshold)
                .orderByAsc(DishInventoryDO::getRemainingStock)
                .orderByAsc(DishInventoryDO::getInventoryDate));
    }

    default List<DishInventoryDO> selectExpiredList(LocalDate beforeDate) {
        return selectList(new LambdaQueryWrapperX<DishInventoryDO>()
                .lt(DishInventoryDO::getInventoryDate, beforeDate)
                .orderByAsc(DishInventoryDO::getInventoryDate));
    }

    /**
     * 乐观锁扣减库存
     *
     * @param id       库存ID
     * @param quantity 扣减数量
     * @param version  版本号
     * @return 更新的行数
     */
    @Update("UPDATE takeout_dish_inventory SET remaining_stock = remaining_stock - #{quantity}, " +
            "version = version + 1, update_time = NOW() " +
            "WHERE id = #{id} AND version = #{version} AND remaining_stock >= #{quantity} AND deleted = 0")
    int decreaseStock(@Param("id") Long id, @Param("quantity") Integer quantity, @Param("version") Integer version);

    /**
     * 乐观锁增加库存（用于释放预留库存）
     *
     * @param id       库存ID
     * @param quantity 增加数量
     * @param version  版本号
     * @return 更新的行数
     */
    @Update("UPDATE takeout_dish_inventory SET remaining_stock = remaining_stock + #{quantity}, " +
            "version = version + 1, update_time = NOW() " +
            "WHERE id = #{id} AND version = #{version} AND deleted = 0")
    int increaseStock(@Param("id") Long id, @Param("quantity") Integer quantity, @Param("version") Integer version);

    /**
     * 批量设置总库存
     *
     * @param merchantId 商家ID
     * @param dishId     菜品ID
     * @param totalStock 总库存
     * @return 更新的行数
     */
    @Update("UPDATE takeout_dish_inventory SET total_stock = #{totalStock}, " +
            "remaining_stock = #{totalStock}, version = version + 1, update_time = NOW() " +
            "WHERE merchant_id = #{merchantId} AND dish_id = #{dishId} AND inventory_date >= CURDATE() AND deleted = 0")
    int batchSetTotalStock(@Param("merchantId") Long merchantId, @Param("dishId") Long dishId, 
                          @Param("totalStock") Integer totalStock);

    default Long selectTotalStockByDish(Long dishId, LocalDate inventoryDate) {
        return selectObjs(new LambdaQueryWrapperX<DishInventoryDO>()
                .select(DishInventoryDO::getTotalStock)
                .eq(DishInventoryDO::getDishId, dishId)
                .eq(DishInventoryDO::getInventoryDate, inventoryDate))
                .stream()
                .mapToLong(obj -> Long.parseLong(obj.toString()))
                .sum();
    }

    default Long selectRemainingStockByDish(Long dishId, LocalDate inventoryDate) {
        return selectObjs(new LambdaQueryWrapperX<DishInventoryDO>()
                .select(DishInventoryDO::getRemainingStock)
                .eq(DishInventoryDO::getDishId, dishId)
                .eq(DishInventoryDO::getInventoryDate, inventoryDate))
                .stream()
                .mapToLong(obj -> Long.parseLong(obj.toString()))
                .sum();
    }

}