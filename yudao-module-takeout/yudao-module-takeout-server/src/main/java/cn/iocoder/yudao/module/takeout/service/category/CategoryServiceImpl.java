package cn.iocoder.yudao.module.takeout.service.category;

import cn.iocoder.yudao.module.takeout.dal.dataobject.category.CategoryDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.cuisine.CuisineCategoryDO;
import cn.iocoder.yudao.module.takeout.service.cuisine.CuisineCategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 分类 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class CategoryServiceImpl implements CategoryService {

    @Resource
    private CuisineCategoryService cuisineCategoryService;

    @Override
    public List<CategoryDO> getPopularCategories(Integer limit) {
        try {
            // 获取热门菜系分类
            List<CuisineCategoryDO> cuisineList = cuisineCategoryService.getEnabledCuisineCategoryList();
            
            List<CategoryDO> categoryList = cuisineList.stream()
                    .filter(cuisine -> cuisine.getStatus() == 1) // 只要启用的
                    .sorted((a, b) -> Integer.compare(a.getSortOrder() != null ? a.getSortOrder() : 999, 
                                                      b.getSortOrder() != null ? b.getSortOrder() : 999)) // 按排序升序
                    .limit(limit != null && limit > 0 ? limit : 10)
                    .map(this::convertToCategoryDO)
                    .collect(Collectors.toList());
            
            // 如果菜系分类不足，返回默认分类
            if (categoryList.isEmpty()) {
                return getDefaultCategories(limit);
            }
            
            return categoryList;
        } catch (Exception e) {
            log.error("获取热门分类失败", e);
            return getDefaultCategories(limit);
        }
    }

    @Override
    public List<CategoryDO> getEnabledCategoryList() {
        try {
            List<CuisineCategoryDO> cuisineList = cuisineCategoryService.getEnabledCuisineCategoryList();
            return cuisineList.stream()
                    .map(this::convertToCategoryDO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取启用分类列表失败", e);
            return getDefaultCategories(10);
        }
    }

    @Override
    public CategoryDO getCategory(Long id) {
        try {
            CuisineCategoryDO cuisine = cuisineCategoryService.getCuisineCategory(id);
            return cuisine != null ? convertToCategoryDO(cuisine) : null;
        } catch (Exception e) {
            log.error("获取分类失败，ID: {}", id, e);
            return null;
        }
    }

    /**
     * 将CuisineCategoryDO转换为CategoryDO
     */
    private CategoryDO convertToCategoryDO(CuisineCategoryDO cuisine) {
        CategoryDO category = new CategoryDO();
        category.setId(cuisine.getId());
        category.setName(cuisine.getName());
        category.setImageUrl(cuisine.getIconUrl()); // 使用iconUrl字段
        category.setDescription("精选" + cuisine.getName()); // 提供默认描述
        category.setStatus(cuisine.getStatus());
        category.setSort(cuisine.getSortOrder()); // 使用sortOrder字段
        category.setPopular(true); // 菜系默认设为热门
        return category;
    }

    /**
     * 获取默认分类列表
     */
    private List<CategoryDO> getDefaultCategories(Integer limit) {
        List<CategoryDO> defaultCategories = List.of(
            createDefaultCategory(1L, "川菜", "http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/b64107fc02f1df02716260a70445472f8f31fb544f86a605210bef88d00749ae.jpg"),
            createDefaultCategory(2L, "粤菜", "http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/6d45774b5cc0a6b25773ba5b400332dce8ca38a2471d52555bd343384f6d0e5e.jpg"),
            createDefaultCategory(3L, "湘菜", "http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/dd3d4e44da69688f72ea0851979fcfd6fd3bdf7ee205db87fa2536b248d7152a.jpg"),
            createDefaultCategory(4L, "鲁菜", "http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/b64107fc02f1df02716260a70445472f8f31fb544f86a605210bef88d00749ae.jpg"),
            createDefaultCategory(5L, "苏菜", "http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/6d45774b5cc0a6b25773ba5b400332dce8ca38a2471d52555bd343384f6d0e5e.jpg")
        );

        int actualLimit = (limit != null && limit > 0) ? Math.min(limit, defaultCategories.size()) : defaultCategories.size();
        return defaultCategories.subList(0, actualLimit);
    }

    /**
     * 创建默认分类
     */
    private CategoryDO createDefaultCategory(Long id, String name, String imageUrl) {
        CategoryDO category = new CategoryDO();
        category.setId(id);
        category.setName(name);
        category.setImageUrl(imageUrl);
        category.setDescription(name + "美味佳肴");
        category.setStatus(1);
        category.setSort(id.intValue());
        category.setPopular(true);
        return category;
    }
}
