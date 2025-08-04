package cn.iocoder.yudao.module.takeout.service.beverage;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.beverage.vo.BeverageCategoryPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.beverage.vo.BeverageCategorySaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.beverage.BeverageCategoryDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.beverage.BeverageCategoryMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.*;

/**
 * 饮品分类字典 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class BeverageCategoryServiceImpl implements BeverageCategoryService {

    @Resource
    private BeverageCategoryMapper beverageCategoryMapper;

    @Override
    public Long createBeverageCategory(@Valid BeverageCategorySaveReqVO createReqVO) {
        // 校验饮品名称唯一
        validateBeverageCategoryNameUnique(null, createReqVO.getName());
        
        // 插入
        BeverageCategoryDO beverageCategory = BeanUtils.toBean(createReqVO, BeverageCategoryDO.class);
        beverageCategoryMapper.insert(beverageCategory);
        // 返回
        return beverageCategory.getId();
    }

    @Override
    public void updateBeverageCategory(@Valid BeverageCategorySaveReqVO updateReqVO) {
        // 校验存在
        validateBeverageCategoryExists(updateReqVO.getId());
        // 校验饮品名称唯一
        validateBeverageCategoryNameUnique(updateReqVO.getId(), updateReqVO.getName());
        
        // 更新
        BeverageCategoryDO updateObj = BeanUtils.toBean(updateReqVO, BeverageCategoryDO.class);
        beverageCategoryMapper.updateById(updateObj);
    }

    @Override
    public void deleteBeverageCategory(Long id) {
        // 校验存在
        validateBeverageCategoryExists(id);
        // 删除
        beverageCategoryMapper.deleteById(id);
    }

    private void validateBeverageCategoryNameUnique(Long id, String name) {
        BeverageCategoryDO beverageCategory = beverageCategoryMapper.selectByName(name);
        if (beverageCategory == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的饮品
        if (id == null) {
            throw exception(BEVERAGE_CATEGORY_NAME_DUPLICATE);
        }
        if (!beverageCategory.getId().equals(id)) {
            throw exception(BEVERAGE_CATEGORY_NAME_DUPLICATE);
        }
    }

    @Override
    public void validateBeverageCategoryExists(Long id) {
        if (beverageCategoryMapper.selectById(id) == null) {
            throw exception(BEVERAGE_CATEGORY_NOT_EXISTS);
        }
    }

    @Override
    public BeverageCategoryDO getBeverageCategory(Long id) {
        return beverageCategoryMapper.selectById(id);
    }

    @Override
    public PageResult<BeverageCategoryDO> getBeverageCategoryPage(BeverageCategoryPageReqVO pageReqVO) {
        return beverageCategoryMapper.selectPage(pageReqVO);
    }

    @Override
    public List<BeverageCategoryDO> getBeverageCategoryList(BeverageCategoryPageReqVO exportReqVO) {
        return beverageCategoryMapper.selectPage(exportReqVO).getList();
    }

    @Override
    public List<BeverageCategoryDO> getEnabledBeverageCategoryList() {
        return beverageCategoryMapper.selectListByStatus(1);
    }

}