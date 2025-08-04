package cn.iocoder.yudao.module.takeout.service.inventory;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.inventory.vo.DishInventoryOperateReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.inventory.vo.DishInventoryPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.inventory.vo.DishInventorySaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.inventory.DishInventoryDO;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;

/**
 * 菜品库存管理 Service 接口
 *
 * @author 芋道源码
 */
public interface DishInventoryService {

    /**
     * 创建菜品库存
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDishInventory(@Valid DishInventorySaveReqVO createReqVO);

    /**
     * 更新菜品库存
     *
     * @param updateReqVO 更新信息
     */
    void updateDishInventory(@Valid DishInventorySaveReqVO updateReqVO);

    /**
     * 删除菜品库存
     *
     * @param id 编号
     */
    void deleteDishInventory(Long id);

    /**
     * 获得菜品库存
     *
     * @param id 编号
     * @return 菜品库存
     */
    DishInventoryDO getDishInventory(Long id);

    /**
     * 获得菜品库存分页
     *
     * @param pageReqVO 分页查询
     * @return 菜品库存分页
     */
    PageResult<DishInventoryDO> getDishInventoryPage(DishInventoryPageReqVO pageReqVO);

    /**
     * 获得菜品库存列表，用于导出
     *
     * @param exportReqVO 查询条件
     * @return 菜品库存列表
     */
    List<DishInventoryDO> getDishInventoryList(DishInventoryPageReqVO exportReqVO);

    /**
     * 根据唯一键获取库存
     *
     * @param merchantId      商家ID
     * @param dishId          菜品ID
     * @param deliveryPointId 取餐点ID
     * @param inventoryDate   库存日期
     * @param timeSlot        时段分类
     * @return 库存信息
     */
    DishInventoryDO getDishInventoryByUniqueKey(Long merchantId, Long dishId, Long deliveryPointId,
                                               LocalDate inventoryDate, Integer timeSlot);

    /**
     * 获取商家指定日期的库存列表
     *
     * @param merchantId    商家ID
     * @param inventoryDate 库存日期
     * @return 库存列表
     */
    List<DishInventoryDO> getDishInventoryListByMerchantAndDate(Long merchantId, LocalDate inventoryDate);

    /**
     * 扣减库存（下单时调用）
     *
     * @param operateReqVO 操作请求
     * @return 是否成功
     */
    boolean decreaseStock(@Valid DishInventoryOperateReqVO operateReqVO);

    /**
     * 增加库存（取消订单时调用）
     *
     * @param operateReqVO 操作请求
     * @return 是否成功
     */
    boolean increaseStock(@Valid DishInventoryOperateReqVO operateReqVO);

    /**
     * 预留库存（支付前预留）
     *
     * @param operateReqVO 操作请求
     * @return 是否成功
     */
    boolean reserveStock(@Valid DishInventoryOperateReqVO operateReqVO);

    /**
     * 释放预留库存（支付失败时调用）
     *
     * @param operateReqVO 操作请求
     * @return 是否成功
     */
    boolean releaseReservedStock(@Valid DishInventoryOperateReqVO operateReqVO);

    /**
     * 检查库存是否充足
     *
     * @param merchantId      商家ID
     * @param dishId          菜品ID
     * @param deliveryPointId 取餐点ID
     * @param inventoryDate   库存日期
     * @param timeSlot        时段分类
     * @param quantity        需要数量
     * @return 是否充足
     */
    boolean checkStockAvailable(Long merchantId, Long dishId, Long deliveryPointId,
                               LocalDate inventoryDate, Integer timeSlot, Integer quantity);

    /**
     * 批量设置菜品的总库存
     *
     * @param merchantId 商家ID
     * @param dishId     菜品ID
     * @param totalStock 总库存
     */
    void batchSetTotalStock(Long merchantId, Long dishId, Integer totalStock);

    /**
     * 获取低库存预警列表
     *
     * @param merchantId 商家ID
     * @param threshold  预警阈值
     * @return 低库存列表
     */
    List<DishInventoryDO> getLowStockList(Long merchantId, Integer threshold);

    /**
     * 清理过期库存
     *
     * @param beforeDate 清理此日期之前的库存
     * @return 清理的记录数
     */
    int cleanExpiredInventory(LocalDate beforeDate);

    /**
     * 获取菜品的总库存
     *
     * @param dishId        菜品ID
     * @param inventoryDate 库存日期
     * @return 总库存
     */
    Long getTotalStockByDish(Long dishId, LocalDate inventoryDate);

    /**
     * 获取菜品的剩余库存
     *
     * @param dishId        菜品ID
     * @param inventoryDate 库存日期
     * @return 剩余库存
     */
    Long getRemainingStockByDish(Long dishId, LocalDate inventoryDate);

    /**
     * 初始化菜品库存（新菜品上架时调用）
     *
     * @param merchantId 商家ID
     * @param dishId     菜品ID
     * @param days       初始化天数
     * @param dailyStock 每日库存
     */
    void initDishInventory(Long merchantId, Long dishId, Integer days, Integer dailyStock);

    /**
     * 校验菜品库存是否存在
     *
     * @param id 菜品库存编号
     */
    void validateDishInventoryExists(Long id);

}