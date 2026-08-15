package cn.iocoder.yudao.module.takeout.service.dish;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.dish.vo.DishPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.dish.vo.DishSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.dish.DishMapper;
import cn.iocoder.yudao.module.takeout.service.lunchbox.LunchBoxService;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.*;

/**
 * 外卖菜品 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class DishServiceImpl implements DishService {

    @Resource
    private DishMapper dishMapper;

    @Resource
    private MerchantService merchantService;

    @Resource
    private LunchBoxService lunchBoxService;

    @Override
    public Long createDish(@Valid DishSaveReqVO createReqVO) {
        // 校验商家存在
        merchantService.validateMerchantExists(createReqVO.getMerchantId());
        if (createReqVO.getLunchBoxId() == null) {
            throw exception(LUNCH_BOX_REQUIRED);
        }
        lunchBoxService.validateLunchBoxOwned(createReqVO.getMerchantId(), createReqVO.getLunchBoxId());
        // 校验菜品名称唯一（同商家同餐盒）
        validateDishNameUnique(createReqVO.getMerchantId(), createReqVO.getLunchBoxId(), null, createReqVO.getName());
        
        // 插入
        DishDO dish = BeanUtils.toBean(createReqVO, DishDO.class);
        // 设置默认值
        if (dish.getStatus() == null) {
            dish.setStatus(0); // 默认草稿状态
        }
        if (dish.getCategory() == null) {
            dish.setCategory(1); // 默认普通分类
        }
        if (dish.getSalesCycle() == null) {
            dish.setSalesCycle(3); // 默认全天销售
        }
        if (dish.getProductType() == null) {
            dish.setProductType(dish.getBeverageCategoryId() != null ? 2 : 1);
        }
        dishMapper.insert(dish);
        // 返回
        return dish.getId();
    }

    @Override
    public void updateDish(@Valid DishSaveReqVO updateReqVO) {
        // 校验存在
        DishDO existing = getDish(updateReqVO.getId());
        if (existing == null) {
            throw exception(DISH_NOT_EXISTS);
        }
        // 校验商家存在
        merchantService.validateMerchantExists(updateReqVO.getMerchantId());
        Long lunchBoxId = updateReqVO.getLunchBoxId() != null ? updateReqVO.getLunchBoxId() : existing.getLunchBoxId();
        if (lunchBoxId != null) {
            lunchBoxService.validateLunchBoxOwned(updateReqVO.getMerchantId(), lunchBoxId);
        }
        // 校验菜品名称唯一
        validateDishNameUnique(updateReqVO.getMerchantId(), lunchBoxId, updateReqVO.getId(), updateReqVO.getName());
        
        // 更新
        DishDO updateObj = BeanUtils.toBean(updateReqVO, DishDO.class);
        updateObj.setLunchBoxId(lunchBoxId);
        dishMapper.updateById(updateObj);
    }

    @Override
    public void deleteDish(Long id) {
        // 校验存在
        validateDishExists(id);
        // 删除
        dishMapper.deleteById(id);
    }

    private void validateDishNameUnique(Long merchantId, Long lunchBoxId, Long id, String name) {
        DishDO dish = lunchBoxId != null
                ? dishMapper.selectByMerchantIdAndLunchBoxIdAndName(merchantId, lunchBoxId, name)
                : dishMapper.selectByMerchantIdAndName(merchantId, name);
        if (dish == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的菜品
        if (id == null) {
            throw exception(DISH_NAME_DUPLICATE);
        }
        if (!dish.getId().equals(id)) {
            throw exception(DISH_NAME_DUPLICATE);
        }
    }

    @Override
    public void validateDishExists(Long id) {
        if (dishMapper.selectById(id) == null) {
            throw exception(DISH_NOT_EXISTS);
        }
    }

    @Override
    public DishDO getDish(Long id) {
        return dishMapper.selectById(id);
    }

    @Override
    public PageResult<DishDO> getDishPage(DishPageReqVO pageReqVO) {
        return dishMapper.selectPage(pageReqVO);
    }

    @Override
    public List<DishDO> getDishList(DishPageReqVO exportReqVO) {
        return dishMapper.selectPage(exportReqVO).getList();
    }

    @Override
    public List<DishDO> getDishListByMerchantId(Long merchantId) {
        return dishMapper.selectListByMerchantId(merchantId);
    }

    @Override
    public List<DishDO> getDishListByMerchantIdAndLunchBoxId(Long merchantId, Long lunchBoxId) {
        return dishMapper.selectListByMerchantIdAndLunchBoxId(merchantId, lunchBoxId);
    }

    @Override
    public List<DishDO> getManageDishListByMerchantIdAndLunchBoxId(Long merchantId, Long lunchBoxId) {
        return dishMapper.selectAllByMerchantIdAndLunchBoxId(merchantId, lunchBoxId);
    }

    @Override
    public List<DishDO> getDishListByMerchantCuisineId(Long merchantCuisineId) {
        return dishMapper.selectListByMerchantCuisineId(merchantCuisineId);
    }

    @Override
    public List<DishDO> getRecommendedDishList(Long merchantId, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10; // 默认10个
        }
        return dishMapper.selectRecommendedList(merchantId, limit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDishStatus(Long id, Integer status) {
        DishDO dish = getDish(id);
        if (dish == null) {
            throw exception(DISH_NOT_EXISTS);
        }

        // 更新状态
        DishDO updateObj = new DishDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        dishMapper.updateById(updateObj);

        log.info("菜品状态更新：菜品ID={}, 菜品名称={}, 旧状态={}, 新状态={}", 
                id, dish.getName(), dish.getStatus(), status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDishRating(Long id, BigDecimal rating) {
        DishDO dish = getDish(id);
        if (dish == null) {
            throw exception(DISH_NOT_EXISTS);
        }

        // 计算新的平均评分
        BigDecimal currentRating = dish.getRating() != null ? dish.getRating() : BigDecimal.ZERO;
        Integer currentCount = dish.getRatingCount() != null ? dish.getRatingCount() : 0;
        
        BigDecimal newRating = currentRating.multiply(BigDecimal.valueOf(currentCount))
                .add(rating)
                .divide(BigDecimal.valueOf(currentCount + 1), 2, BigDecimal.ROUND_HALF_UP);

        // 更新评分
        DishDO updateObj = new DishDO();
        updateObj.setId(id);
        updateObj.setRating(newRating);
        updateObj.setRatingCount(currentCount + 1);
        updateObj.setLastRatedAt(LocalDateTime.now());
        dishMapper.updateById(updateObj);

        log.info("菜品评分更新：菜品ID={}, 菜品名称={}, 新评分={}, 评分次数={}", 
                id, dish.getName(), newRating, currentCount + 1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void increaseDishSales(Long id, Integer quantity) {
        DishDO dish = getDish(id);
        if (dish == null) {
            throw exception(DISH_NOT_EXISTS);
        }

        // 增加销量
        DishDO updateObj = new DishDO();
        updateObj.setId(id);
        updateObj.setCumulativeSales((dish.getCumulativeSales() != null ? dish.getCumulativeSales() : 0) + quantity);
        updateObj.setMonthlySales((dish.getMonthlySales() != null ? dish.getMonthlySales() : 0) + quantity);
        dishMapper.updateById(updateObj);

        log.info("菜品销量更新：菜品ID={}, 菜品名称={}, 增加销量={}", 
                id, dish.getName(), quantity);
    }

    @Override
    public List<DishDO> getRecommendedDishes(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10; // 默认10个
        }
        
        // 获取全局推荐菜品（状态为上架且推荐的菜品）
        return dishMapper.selectGlobalRecommendedList(limit);
    }

}