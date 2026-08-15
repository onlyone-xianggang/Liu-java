package cn.iocoder.yudao.module.takeout.service.dish;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.dish.vo.DishPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.dish.vo.DishSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishDO;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

/**
 * 外卖菜品 Service 接口
 *
 * @author 芋道源码
 */
public interface DishService {

    /**
     * 创建菜品
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDish(@Valid DishSaveReqVO createReqVO);

    /**
     * 更新菜品
     *
     * @param updateReqVO 更新信息
     */
    void updateDish(@Valid DishSaveReqVO updateReqVO);

    /**
     * 删除菜品
     *
     * @param id 编号
     */
    void deleteDish(Long id);

    /**
     * 获得菜品
     *
     * @param id 编号
     * @return 菜品
     */
    DishDO getDish(Long id);

    /**
     * 获得菜品分页
     *
     * @param pageReqVO 分页查询
     * @return 菜品分页
     */
    PageResult<DishDO> getDishPage(DishPageReqVO pageReqVO);

    /**
     * 获得菜品列表，用于导出
     *
     * @param exportReqVO 查询条件
     * @return 菜品列表
     */
    List<DishDO> getDishList(DishPageReqVO exportReqVO);

    /**
     * 获得商家的菜品列表
     *
     * @param merchantId 商家ID
     * @return 菜品列表
     */
    List<DishDO> getDishListByMerchantId(Long merchantId);

    /**
     * 获得商家指定餐盒下的上架菜品列表
     */
    List<DishDO> getDishListByMerchantIdAndLunchBoxId(Long merchantId, Long lunchBoxId);

    /**
     * 获得商家指定餐盒下全部菜品（含下架，店主管理用）
     */
    List<DishDO> getManageDishListByMerchantIdAndLunchBoxId(Long merchantId, Long lunchBoxId);

    /**
     * 获得菜系的菜品列表
     *
     * @param merchantCuisineId 商家菜系ID
     * @return 菜品列表
     */
    List<DishDO> getDishListByMerchantCuisineId(Long merchantCuisineId);

    /**
     * 获得推荐菜品列表
     *
     * @param merchantId 商家ID
     * @param limit 限制数量
     * @return 推荐菜品列表
     */
    List<DishDO> getRecommendedDishList(Long merchantId, Integer limit);

    /**
     * 更新菜品状态
     *
     * @param id 菜品ID
     * @param status 新状态
     */
    void updateDishStatus(Long id, Integer status);

    /**
     * 更新菜品评分
     *
     * @param id 菜品ID
     * @param rating 评分
     */
    void updateDishRating(Long id, BigDecimal rating);

    /**
     * 增加菜品销量
     *
     * @param id 菜品ID
     * @param quantity 销量
     */
    void increaseDishSales(Long id, Integer quantity);

    /**
     * 校验菜品是否存在
     *
     * @param id 菜品编号
     */
    void validateDishExists(Long id);

    /**
     * 获取推荐菜品列表（不限制商家）
     *
     * @param limit 限制数量
     * @return 推荐菜品列表
     */
    List<DishDO> getRecommendedDishes(Integer limit);

}