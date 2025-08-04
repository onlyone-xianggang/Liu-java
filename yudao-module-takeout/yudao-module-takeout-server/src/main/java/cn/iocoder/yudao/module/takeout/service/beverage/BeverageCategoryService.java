package cn.iocoder.yudao.module.takeout.service.beverage;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.beverage.vo.BeverageCategoryPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.beverage.vo.BeverageCategorySaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.beverage.BeverageCategoryDO;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 饮品分类字典 Service 接口
 *
 * @author 芋道源码
 */
public interface BeverageCategoryService {

    /**
     * 创建饮品分类字典
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createBeverageCategory(@Valid BeverageCategorySaveReqVO createReqVO);

    /**
     * 更新饮品分类字典
     *
     * @param updateReqVO 更新信息
     */
    void updateBeverageCategory(@Valid BeverageCategorySaveReqVO updateReqVO);

    /**
     * 删除饮品分类字典
     *
     * @param id 编号
     */
    void deleteBeverageCategory(Long id);

    /**
     * 获得饮品分类字典
     *
     * @param id 编号
     * @return 饮品分类字典
     */
    BeverageCategoryDO getBeverageCategory(Long id);

    /**
     * 获得饮品分类字典分页
     *
     * @param pageReqVO 分页查询
     * @return 饮品分类字典分页
     */
    PageResult<BeverageCategoryDO> getBeverageCategoryPage(BeverageCategoryPageReqVO pageReqVO);

    /**
     * 获得饮品分类字典列表，用于导出
     *
     * @param exportReqVO 查询条件
     * @return 饮品分类字典列表
     */
    List<BeverageCategoryDO> getBeverageCategoryList(BeverageCategoryPageReqVO exportReqVO);

    /**
     * 获得启用的饮品分类字典列表
     *
     * @return 饮品分类字典列表
     */
    List<BeverageCategoryDO> getEnabledBeverageCategoryList();

    /**
     * 校验饮品分类字典是否存在
     *
     * @param id 饮品分类字典编号
     */
    void validateBeverageCategoryExists(Long id);

}