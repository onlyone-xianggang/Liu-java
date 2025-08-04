package cn.iocoder.yudao.module.takeout.service.cuisine;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.cuisine.vo.CuisineCategoryPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.cuisine.vo.CuisineCategorySaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.cuisine.CuisineCategoryDO;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 菜系字典 Service 接口
 *
 * @author 芋道源码
 */
public interface CuisineCategoryService {

    /**
     * 创建菜系字典
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCuisineCategory(@Valid CuisineCategorySaveReqVO createReqVO);

    /**
     * 更新菜系字典
     *
     * @param updateReqVO 更新信息
     */
    void updateCuisineCategory(@Valid CuisineCategorySaveReqVO updateReqVO);

    /**
     * 删除菜系字典
     *
     * @param id 编号
     */
    void deleteCuisineCategory(Long id);

    /**
     * 获得菜系字典
     *
     * @param id 编号
     * @return 菜系字典
     */
    CuisineCategoryDO getCuisineCategory(Long id);

    /**
     * 获得菜系字典分页
     *
     * @param pageReqVO 分页查询
     * @return 菜系字典分页
     */
    PageResult<CuisineCategoryDO> getCuisineCategoryPage(CuisineCategoryPageReqVO pageReqVO);

    /**
     * 获得菜系字典列表，用于导出
     *
     * @param exportReqVO 查询条件
     * @return 菜系字典列表
     */
    List<CuisineCategoryDO> getCuisineCategoryList(CuisineCategoryPageReqVO exportReqVO);

    /**
     * 获得启用的菜系字典列表
     *
     * @return 菜系字典列表
     */
    List<CuisineCategoryDO> getEnabledCuisineCategoryList();

    /**
     * 校验菜系字典是否存在
     *
     * @param id 菜系字典编号
     */
    void validateCuisineCategoryExists(Long id);

}