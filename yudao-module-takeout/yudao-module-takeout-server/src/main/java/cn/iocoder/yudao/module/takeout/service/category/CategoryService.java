package cn.iocoder.yudao.module.takeout.service.category;

import cn.iocoder.yudao.module.takeout.dal.dataobject.category.CategoryDO;

import java.util.List;

/**
 * 分类 Service 接口
 *
 * @author 芋道源码
 */
public interface CategoryService {

    /**
     * 获取热门分类列表
     *
     * @param limit 限制数量
     * @return 热门分类列表
     */
    List<CategoryDO> getPopularCategories(Integer limit);

    /**
     * 获取所有启用的分类列表
     *
     * @return 分类列表
     */
    List<CategoryDO> getEnabledCategoryList();

    /**
     * 根据ID获取分类
     *
     * @param id 分类ID
     * @return 分类信息
     */
    CategoryDO getCategory(Long id);
}
