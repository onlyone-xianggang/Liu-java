package cn.iocoder.yudao.module.takeout.service.cuisine;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.cuisine.vo.CuisineCategoryPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.cuisine.vo.CuisineCategorySaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.cuisine.CuisineCategoryDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.cuisine.CuisineCategoryMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.*;

/**
 * 菜系字典 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class CuisineCategoryServiceImpl implements CuisineCategoryService {

    @Resource
    private CuisineCategoryMapper cuisineCategoryMapper;

    @Override
    public Long createCuisineCategory(@Valid CuisineCategorySaveReqVO createReqVO) {
        // 校验菜系名称唯一
        validateCuisineCategoryNameUnique(null, createReqVO.getName());
        
        // 插入
        CuisineCategoryDO cuisineCategory = BeanUtils.toBean(createReqVO, CuisineCategoryDO.class);
        cuisineCategoryMapper.insert(cuisineCategory);
        // 返回
        return cuisineCategory.getId();
    }

    @Override
    public void updateCuisineCategory(@Valid CuisineCategorySaveReqVO updateReqVO) {
        // 校验存在
        validateCuisineCategoryExists(updateReqVO.getId());
        // 校验菜系名称唯一
        validateCuisineCategoryNameUnique(updateReqVO.getId(), updateReqVO.getName());
        
        // 更新
        CuisineCategoryDO updateObj = BeanUtils.toBean(updateReqVO, CuisineCategoryDO.class);
        cuisineCategoryMapper.updateById(updateObj);
    }

    @Override
    public void deleteCuisineCategory(Long id) {
        // 校验存在
        validateCuisineCategoryExists(id);
        // 删除
        cuisineCategoryMapper.deleteById(id);
    }

    private void validateCuisineCategoryNameUnique(Long id, String name) {
        CuisineCategoryDO cuisineCategory = cuisineCategoryMapper.selectByName(name);
        if (cuisineCategory == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的菜系
        if (id == null) {
            throw exception(CUISINE_CATEGORY_NAME_DUPLICATE);
        }
        if (!cuisineCategory.getId().equals(id)) {
            throw exception(CUISINE_CATEGORY_NAME_DUPLICATE);
        }
    }

    @Override
    public void validateCuisineCategoryExists(Long id) {
        if (cuisineCategoryMapper.selectById(id) == null) {
            throw exception(CUISINE_CATEGORY_NOT_EXISTS);
        }
    }

    @Override
    public CuisineCategoryDO getCuisineCategory(Long id) {
        return cuisineCategoryMapper.selectById(id);
    }

    @Override
    public PageResult<CuisineCategoryDO> getCuisineCategoryPage(CuisineCategoryPageReqVO pageReqVO) {
        return cuisineCategoryMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CuisineCategoryDO> getCuisineCategoryList(CuisineCategoryPageReqVO exportReqVO) {
        return cuisineCategoryMapper.selectPage(exportReqVO).getList();
    }

    @Override
    public List<CuisineCategoryDO> getEnabledCuisineCategoryList() {
        return cuisineCategoryMapper.selectListByStatus(1);
    }

}