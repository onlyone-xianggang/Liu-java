package cn.iocoder.yudao.module.takeout.service.inventory;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.inventory.vo.DishInventoryOperateReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.inventory.vo.DishInventoryPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.inventory.vo.DishInventorySaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.inventory.DishInventoryDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.inventory.DishInventoryMapper;
import cn.iocoder.yudao.module.takeout.service.dish.DishService;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.*;

/**
 * 菜品库存管理 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class DishInventoryServiceImpl implements DishInventoryService {

    @Resource
    private DishInventoryMapper dishInventoryMapper;

    @Resource
    private MerchantService merchantService;

    @Resource
    private DishService dishService;

    @Override
    public Long createDishInventory(@Valid DishInventorySaveReqVO createReqVO) {
        // 校验商家存在
        merchantService.validateMerchantExists(createReqVO.getMerchantId());
        // 校验菜品存在
        dishService.validateDishExists(createReqVO.getDishId());
        // 校验库存唯一性
        validateInventoryUnique(createReqVO.getMerchantId(), createReqVO.getDishId(), 
                createReqVO.getDeliveryPointId(), createReqVO.getInventoryDate(), 
                createReqVO.getTimeSlot(), null);
        
        // 插入
        DishInventoryDO inventory = BeanUtils.toBean(createReqVO, DishInventoryDO.class);
        // 如果没有设置剩余库存，默认等于总库存
        if (inventory.getRemainingStock() == null) {
            inventory.setRemainingStock(inventory.getTotalStock());
        }
        dishInventoryMapper.insert(inventory);
        
        log.info("创建菜品库存：商家ID={}, 菜品ID={}, 日期={}, 时段={}, 总库存={}", 
                createReqVO.getMerchantId(), createReqVO.getDishId(), createReqVO.getInventoryDate(), 
                createReqVO.getTimeSlot(), createReqVO.getTotalStock());
        
        return inventory.getId();
    }

    @Override
    public void updateDishInventory(@Valid DishInventorySaveReqVO updateReqVO) {
        // 校验存在
        validateDishInventoryExists(updateReqVO.getId());
        // 校验商家存在
        merchantService.validateMerchantExists(updateReqVO.getMerchantId());
        // 校验菜品存在
        dishService.validateDishExists(updateReqVO.getDishId());
        // 校验库存唯一性
        validateInventoryUnique(updateReqVO.getMerchantId(), updateReqVO.getDishId(), 
                updateReqVO.getDeliveryPointId(), updateReqVO.getInventoryDate(), 
                updateReqVO.getTimeSlot(), updateReqVO.getId());
        
        // 更新
        DishInventoryDO updateObj = BeanUtils.toBean(updateReqVO, DishInventoryDO.class);
        dishInventoryMapper.updateById(updateObj);
    }

    @Override
    public void deleteDishInventory(Long id) {
        // 校验存在
        validateDishInventoryExists(id);
        // 删除
        dishInventoryMapper.deleteById(id);
    }

    private void validateInventoryUnique(Long merchantId, Long dishId, Long deliveryPointId, 
                                       LocalDate inventoryDate, Integer timeSlot, Long id) {
        DishInventoryDO inventory = dishInventoryMapper.selectByUniqueKey(
                merchantId, dishId, deliveryPointId, inventoryDate, timeSlot);
        if (inventory == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的库存
        if (id == null) {
            throw exception(INVENTORY_NOT_EXISTS); // 可以增加专门的错误码
        }
        if (!inventory.getId().equals(id)) {
            throw exception(INVENTORY_NOT_EXISTS); // 可以增加专门的错误码
        }
    }

    @Override
    public void validateDishInventoryExists(Long id) {
        if (dishInventoryMapper.selectById(id) == null) {
            throw exception(INVENTORY_NOT_EXISTS);
        }
    }

    @Override
    public DishInventoryDO getDishInventory(Long id) {
        return dishInventoryMapper.selectById(id);
    }

    @Override
    public PageResult<DishInventoryDO> getDishInventoryPage(DishInventoryPageReqVO pageReqVO) {
        return dishInventoryMapper.selectPage(pageReqVO);
    }

    @Override
    public List<DishInventoryDO> getDishInventoryList(DishInventoryPageReqVO exportReqVO) {
        return dishInventoryMapper.selectPage(exportReqVO).getList();
    }

    @Override
    public DishInventoryDO getDishInventoryByUniqueKey(Long merchantId, Long dishId, Long deliveryPointId,
                                                      LocalDate inventoryDate, Integer timeSlot) {
        return dishInventoryMapper.selectByUniqueKey(merchantId, dishId, deliveryPointId, inventoryDate, timeSlot);
    }

    @Override
    public List<DishInventoryDO> getDishInventoryListByMerchantAndDate(Long merchantId, LocalDate inventoryDate) {
        return dishInventoryMapper.selectListByMerchantAndDate(merchantId, inventoryDate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @Retryable(value = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 100))
    public boolean decreaseStock(@Valid DishInventoryOperateReqVO operateReqVO) {
        DishInventoryDO inventory = resolveInventory(
                operateReqVO.getMerchantId(), operateReqVO.getDishId(),
                operateReqVO.getDeliveryPointId(), operateReqVO.getInventoryDate(),
                operateReqVO.getTimeSlot());
        if (inventory == null) {
            log.info("未配置库存，跳过扣减：{}", operateReqVO);
            return true;
        }
        
        // 检查库存是否充足
        if (inventory.getRemainingStock() < operateReqVO.getQuantity()) {
            log.warn("库存不足：需要={}, 剩余={}, 库存ID={}", 
                    operateReqVO.getQuantity(), inventory.getRemainingStock(), inventory.getId());
            throw exception(INVENTORY_NOT_ENOUGH);
        }
        
        // 乐观锁扣减库存
        int updateCount = dishInventoryMapper.decreaseStock(
                inventory.getId(), operateReqVO.getQuantity(), inventory.getVersion());
        
        if (updateCount > 0) {
            log.info("库存扣减成功：库存ID={}, 扣减数量={}, 原因={}", 
                    inventory.getId(), operateReqVO.getQuantity(), operateReqVO.getReason());
            return true;
        } else {
            log.warn("库存扣减失败（乐观锁冲突）：库存ID={}, 扣减数量={}", 
                    inventory.getId(), operateReqVO.getQuantity());
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @Retryable(value = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 100))
    public boolean increaseStock(@Valid DishInventoryOperateReqVO operateReqVO) {
        DishInventoryDO inventory = resolveInventory(
                operateReqVO.getMerchantId(), operateReqVO.getDishId(),
                operateReqVO.getDeliveryPointId(), operateReqVO.getInventoryDate(),
                operateReqVO.getTimeSlot());
        if (inventory == null) {
            log.info("未配置库存，跳过恢复：{}", operateReqVO);
            return true;
        }
        
        // 乐观锁增加库存
        int updateCount = dishInventoryMapper.increaseStock(
                inventory.getId(), operateReqVO.getQuantity(), inventory.getVersion());
        
        if (updateCount > 0) {
            log.info("库存增加成功：库存ID={}, 增加数量={}, 原因={}", 
                    inventory.getId(), operateReqVO.getQuantity(), operateReqVO.getReason());
            return true;
        } else {
            log.warn("库存增加失败（乐观锁冲突）：库存ID={}, 增加数量={}", 
                    inventory.getId(), operateReqVO.getQuantity());
            return false;
        }
    }

    @Override
    public boolean reserveStock(@Valid DishInventoryOperateReqVO operateReqVO) {
        // 预留库存实际上就是扣减库存，但原因不同
        operateReqVO.setReason("预留库存");
        return decreaseStock(operateReqVO);
    }

    @Override
    public boolean releaseReservedStock(@Valid DishInventoryOperateReqVO operateReqVO) {
        // 释放预留库存实际上就是增加库存
        operateReqVO.setReason("释放预留库存");
        return increaseStock(operateReqVO);
    }

    @Override
    public boolean checkStockAvailable(Long merchantId, Long dishId, Long deliveryPointId,
                                     LocalDate inventoryDate, Integer timeSlot, Integer quantity) {
        DishInventoryDO inventory = resolveInventory(merchantId, dishId, deliveryPointId, inventoryDate, timeSlot);
        if (inventory == null) {
            return true;
        }
        return inventory.getRemainingStock() >= quantity;
    }

    /**
     * 优先取餐点库存，不存在时回退全局库存（deliveryPointId=null）
     */
    private DishInventoryDO resolveInventory(Long merchantId, Long dishId, Long deliveryPointId,
                                             LocalDate inventoryDate, Integer timeSlot) {
        DishInventoryDO inventory = getDishInventoryByUniqueKey(
                merchantId, dishId, deliveryPointId, inventoryDate, timeSlot);
        if (inventory != null || deliveryPointId == null) {
            return inventory;
        }
        return getDishInventoryByUniqueKey(merchantId, dishId, null, inventoryDate, timeSlot);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSetTotalStock(Long merchantId, Long dishId, Integer totalStock) {
        // 校验商家存在
        merchantService.validateMerchantExists(merchantId);
        // 校验菜品存在
        dishService.validateDishExists(dishId);
        
        int updateCount = dishInventoryMapper.batchSetTotalStock(merchantId, dishId, totalStock);
        
        log.info("批量设置菜品总库存：商家ID={}, 菜品ID={}, 总库存={}, 影响记录数={}", 
                merchantId, dishId, totalStock, updateCount);
    }

    @Override
    public List<DishInventoryDO> getLowStockList(Long merchantId, Integer threshold) {
        if (threshold == null || threshold < 0) {
            threshold = 10; // 默认阈值
        }
        return dishInventoryMapper.selectLowStockList(merchantId, threshold);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cleanExpiredInventory(LocalDate beforeDate) {
        List<DishInventoryDO> expiredList = dishInventoryMapper.selectExpiredList(beforeDate);
        
        if (expiredList.isEmpty()) {
            return 0;
        }
        
        // 批量删除过期库存
        for (DishInventoryDO inventory : expiredList) {
            dishInventoryMapper.deleteById(inventory.getId());
        }
        
        log.info("清理过期库存：清理日期before={}, 清理记录数={}", beforeDate, expiredList.size());
        return expiredList.size();
    }

    @Override
    public Long getTotalStockByDish(Long dishId, LocalDate inventoryDate) {
        return dishInventoryMapper.selectTotalStockByDish(dishId, inventoryDate);
    }

    @Override
    public Long getRemainingStockByDish(Long dishId, LocalDate inventoryDate) {
        return dishInventoryMapper.selectRemainingStockByDish(dishId, inventoryDate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initDishInventory(Long merchantId, Long dishId, Integer days, Integer dailyStock) {
        // 校验商家存在
        merchantService.validateMerchantExists(merchantId);
        // 校验菜品存在
        dishService.validateDishExists(dishId);
        
        LocalDate startDate = LocalDate.now();
        
        for (int i = 0; i < days; i++) {
            LocalDate inventoryDate = startDate.plusDays(i);
            
            // 为午餐和晚餐时段都创建库存
            for (int timeSlot = 1; timeSlot <= 2; timeSlot++) {
                // 检查是否已存在
                DishInventoryDO existing = getDishInventoryByUniqueKey(
                        merchantId, dishId, null, inventoryDate, timeSlot);
                
                if (existing == null) {
                    DishInventoryDO inventory = new DishInventoryDO();
                    inventory.setMerchantId(merchantId);
                    inventory.setDishId(dishId);
                    inventory.setDeliveryPointId(null); // 全局库存
                    inventory.setInventoryDate(inventoryDate);
                    inventory.setTimeSlot(timeSlot);
                    inventory.setTotalStock(dailyStock);
                    inventory.setRemainingStock(dailyStock);
                    inventory.setVersion(0);
                    
                    dishInventoryMapper.insert(inventory);
                }
            }
        }
        
        log.info("初始化菜品库存：商家ID={}, 菜品ID={}, 天数={}, 每日库存={}", 
                merchantId, dishId, days, dailyStock);
    }

}