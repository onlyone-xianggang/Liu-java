package cn.iocoder.yudao.module.takeout.service.dish;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.dish.vo.DishPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.dish.vo.DishSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantCuisineDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.dish.DishMapper;
import cn.iocoder.yudao.module.takeout.service.lunchbox.LunchBoxService;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantCuisineService;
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

    @Resource
    private MerchantCuisineService merchantCuisineService;

    @Override
    public Long createDish(@Valid DishSaveReqVO createReqVO) {
        // 校验商家存在
        merchantService.validateMerchantExists(createReqVO.getMerchantId());
        if (createReqVO.getLunchBoxId() != null) {
            lunchBoxService.validateLunchBoxOwned(createReqVO.getMerchantId(), createReqVO.getLunchBoxId());
        }

        DishDO dish = BeanUtils.toBean(createReqVO, DishDO.class);
        if (dish.getProductType() == null) {
            dish.setProductType(isBeverageRequest(dish) ? 2 : 1);
        }
        if (Integer.valueOf(2).equals(dish.getProductType()) && dish.getBeverageSpecification() != null) {
            dish.setBeverageSpecification(dish.getBeverageSpecification().trim());
        }
        syncFramePrice(dish);
        validateDishUnique(createReqVO.getMerchantId(), dish.getLunchBoxId(), null, dish.getName(),
                dish.getProductType(), dish.getBeverageSpecification());
        dish.setMerchantCuisineId(resolveMerchantCuisineIdForDish(
                createReqVO.getMerchantId(), createReqVO.getMerchantCuisineId(), createReqVO.getCuisineId(),
                createReqVO.getCuisineName(), dish.getProductType()));
        applyDishDefaults(dish);
        dishMapper.insert(dish);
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
        Long lunchBoxId = updateReqVO.getLunchBoxId();
        if (lunchBoxId != null) {
            lunchBoxService.validateLunchBoxOwned(updateReqVO.getMerchantId(), lunchBoxId);
        }

        DishDO updateObj = BeanUtils.toBean(updateReqVO, DishDO.class);
        updateObj.setLunchBoxId(lunchBoxId != null ? lunchBoxId : existing.getLunchBoxId());
        if (updateObj.getProductType() == null) {
            updateObj.setProductType(existing.getProductType());
        }
        if (updateObj.getProductType() == null && isBeverageRequest(updateObj)) {
            updateObj.setProductType(2);
        }
        if (Integer.valueOf(2).equals(updateObj.getProductType()) && updateObj.getBeverageSpecification() != null) {
            updateObj.setBeverageSpecification(updateObj.getBeverageSpecification().trim());
        }
        syncFramePrice(updateObj);
        String spec = updateObj.getBeverageSpecification() != null
                ? updateObj.getBeverageSpecification() : existing.getBeverageSpecification();
        Long uniqueLunchBoxId = updateObj.getLunchBoxId() != null ? updateObj.getLunchBoxId() : existing.getLunchBoxId();
        validateDishUnique(updateReqVO.getMerchantId(), uniqueLunchBoxId, updateReqVO.getId(), updateObj.getName(),
                updateObj.getProductType(), spec);
        Long merchantCuisineRef = firstPositive(updateReqVO.getMerchantCuisineId(), updateReqVO.getCuisineId());
        if (merchantCuisineRef == null && (updateReqVO.getCuisineName() == null || updateReqVO.getCuisineName().isBlank())) {
            merchantCuisineRef = existing.getMerchantCuisineId();
        }
        updateObj.setMerchantCuisineId(resolveMerchantCuisineIdForDish(
                updateReqVO.getMerchantId(), merchantCuisineRef, updateReqVO.getCuisineId(),
                updateReqVO.getCuisineName(), updateObj.getProductType()));
        fillDishFlags(updateObj);
        dishMapper.updateById(updateObj);
    }

    /** 饮品价格与菜品一格价共用 framePrice；旧数据只写了 beveragePrice / unitPrice 时补齐。 */
    private void syncFramePrice(DishDO dish) {
        if (!Integer.valueOf(2).equals(dish.getProductType()) && !isBeverageRequest(dish)) {
            return;
        }
        if (dish.getProductType() == null) {
            dish.setProductType(2);
        }
        if (dish.getFramePrice() == null) {
            dish.setFramePrice(dish.getBeveragePrice() != null ? dish.getBeveragePrice() : dish.getUnitPrice());
        }
        if (dish.getBeveragePrice() == null) {
            dish.setBeveragePrice(dish.getFramePrice());
        }
        if (dish.getUnitPrice() == null) {
            dish.setUnitPrice(dish.getFramePrice());
        }
    }

    private void applyDishDefaults(DishDO dish) {
        if (dish.getStatus() == null) {
            dish.setStatus(0);
        }
        if (dish.getSalesCycle() == null) {
            dish.setSalesCycle(3);
        }
        fillDishFlags(dish);
    }

    /**
     * 补齐荤素/推荐/精选默认值，并同步遗留 category 字段
     */
    private void fillDishFlags(DishDO dish) {
        if (dish.getIsH() == null && !Integer.valueOf(2).equals(dish.getProductType())) {
            dish.setIsH(1);
        }
        if (dish.getIsRecommend() == null) {
            dish.setIsRecommend(0);
        }
        if (dish.getIsSelected() == null) {
            dish.setIsSelected(0);
        }
        if (Integer.valueOf(1).equals(dish.getIsSelected())) {
            dish.setCategory(3);
        } else if (Integer.valueOf(1).equals(dish.getIsRecommend())) {
            dish.setCategory(2);
        } else if (dish.getCategory() == null) {
            dish.setCategory(1);
        } else if (!Integer.valueOf(1).equals(dish.getIsRecommend())
                && !Integer.valueOf(1).equals(dish.getIsSelected())) {
            dish.setCategory(1);
        }
    }

    /**
     * 解析并校验菜品所属菜系，返回应落库的商家菜系主键 id。
     * <p>
     * 入参可传主键 id，也可传创建菜系时的自定义 cuisineId。
     * 外部端有时把 merchantCuisineId 传成 0，同时带上菜系名称，此时按本店名称匹配。
     */
    private Long resolveMerchantCuisineIdForDish(Long merchantId, Long merchantCuisineRef, Long cuisineId,
                                                  String cuisineName, Integer productType) {
        Long ref = firstPositive(merchantCuisineRef, cuisineId);
        if (ref != null) {
            MerchantCuisineDO merchantCuisine = merchantCuisineService.resolveMerchantCuisine(merchantId, ref);
            if (merchantCuisine != null) {
                return merchantCuisine.getId();
            }
        }
        MerchantCuisineDO byName = merchantCuisineService.getMerchantCuisineByName(merchantId, cuisineName);
        if (byName != null) {
            return byName.getId();
        }
        if (Integer.valueOf(2).equals(productType) && ref == null
                && (cuisineName == null || cuisineName.isBlank())) {
            return null;
        }
        throw exception(MERCHANT_CUISINE_NOT_EXISTS);
    }

    private static Long firstPositive(Long... values) {
        if (values == null) {
            return null;
        }
        for (Long value : values) {
            if (value != null && value > 0) {
                return value;
            }
        }
        return null;
    }

    @Override
    public void deleteDish(Long id) {
        // 校验存在
        validateDishExists(id);
        // 删除
        dishMapper.deleteById(id);
    }

    private void validateDishUnique(Long merchantId, Long lunchBoxId, Long id, String name,
                                    Integer productType, String beverageSpecification) {
        if (Integer.valueOf(2).equals(productType)) {
            DishDO dish = dishMapper.selectBeverageByMerchantIdAndNameAndSpec(
                    merchantId, lunchBoxId, name, beverageSpecification);
            if (dish == null) {
                return;
            }
            if (id == null || !dish.getId().equals(id)) {
                throw exception(DISH_BEVERAGE_DUPLICATE);
            }
            return;
        }
        validateDishNameUnique(merchantId, lunchBoxId, id, name);
    }

    private static boolean isBeverageRequest(DishDO dish) {
        return Integer.valueOf(2).equals(dish.getProductType())
                || dish.getBeverageCategoryId() != null
                || dish.getBeveragePrice() != null
                || (dish.getBeverageSpecification() != null && !dish.getBeverageSpecification().isBlank());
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