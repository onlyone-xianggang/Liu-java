package cn.iocoder.yudao.module.takeout.service.merchant;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantCuisinePageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantCuisineSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantCuisineDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.merchant.MerchantCuisineMapper;
import cn.iocoder.yudao.module.takeout.service.cuisine.CuisineCategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.*;

/**
 * 商家菜系关联 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class MerchantCuisineServiceImpl implements MerchantCuisineService {

    @Resource
    private MerchantCuisineMapper merchantCuisineMapper;

    @Resource
    private MerchantService merchantService;

    @Resource
    private CuisineCategoryService cuisineCategoryService;

    @Override
    public Long createMerchantCuisine(@Valid MerchantCuisineSaveReqVO createReqVO) {
        // 校验商家存在
        merchantService.validateMerchantExists(createReqVO.getMerchantId());
        // 校验菜系存在
        cuisineCategoryService.validateCuisineCategoryExists(createReqVO.getCuisineId());
        // 校验商家菜系关联唯一
        validateMerchantCuisineUnique(createReqVO.getMerchantId(), createReqVO.getCuisineId(), null);
        // 校验商家菜系名称唯一
        validateMerchantCuisineNameUnique(createReqVO.getMerchantId(), null, createReqVO.getName());
        
        // 插入
        MerchantCuisineDO merchantCuisine = BeanUtils.toBean(createReqVO, MerchantCuisineDO.class);
        merchantCuisineMapper.insert(merchantCuisine);
        // 返回
        return merchantCuisine.getId();
    }

    @Override
    public void updateMerchantCuisine(@Valid MerchantCuisineSaveReqVO updateReqVO) {
        // 校验存在
        validateMerchantCuisineExists(updateReqVO.getId());
        // 校验商家存在
        merchantService.validateMerchantExists(updateReqVO.getMerchantId());
        // 校验菜系存在
        cuisineCategoryService.validateCuisineCategoryExists(updateReqVO.getCuisineId());
        // 校验商家菜系关联唯一
        validateMerchantCuisineUnique(updateReqVO.getMerchantId(), updateReqVO.getCuisineId(), updateReqVO.getId());
        // 校验商家菜系名称唯一
        validateMerchantCuisineNameUnique(updateReqVO.getMerchantId(), updateReqVO.getId(), updateReqVO.getName());
        
        // 更新
        MerchantCuisineDO updateObj = BeanUtils.toBean(updateReqVO, MerchantCuisineDO.class);
        merchantCuisineMapper.updateById(updateObj);
    }

    @Override
    public void deleteMerchantCuisine(Long id) {
        // 校验存在
        validateMerchantCuisineExists(id);
        // 删除
        merchantCuisineMapper.deleteById(id);
    }

    private void validateMerchantCuisineUnique(Long merchantId, Long cuisineId, Long id) {
        MerchantCuisineDO merchantCuisine = merchantCuisineMapper.selectByMerchantIdAndCuisineId(merchantId, cuisineId);
        if (merchantCuisine == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的关联
        if (id == null) {
            throw exception(MERCHANT_NAME_DUPLICATE); // 可以增加专门的错误码
        }
        if (!merchantCuisine.getId().equals(id)) {
            throw exception(MERCHANT_NAME_DUPLICATE); // 可以增加专门的错误码
        }
    }

    private void validateMerchantCuisineNameUnique(Long merchantId, Long id, String name) {
        MerchantCuisineDO merchantCuisine = merchantCuisineMapper.selectByMerchantIdAndName(merchantId, name);
        if (merchantCuisine == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的菜系
        if (id == null) {
            throw exception(MERCHANT_NAME_DUPLICATE); // 可以增加专门的错误码
        }
        if (!merchantCuisine.getId().equals(id)) {
            throw exception(MERCHANT_NAME_DUPLICATE); // 可以增加专门的错误码
        }
    }

    @Override
    public void validateMerchantCuisineExists(Long id) {
        if (merchantCuisineMapper.selectById(id) == null) {
            throw exception(MERCHANT_NOT_EXISTS); // 可以增加专门的错误码
        }
    }

    @Override
    public MerchantCuisineDO getMerchantCuisine(Long id) {
        return merchantCuisineMapper.selectById(id);
    }

    @Override
    public PageResult<MerchantCuisineDO> getMerchantCuisinePage(MerchantCuisinePageReqVO pageReqVO) {
        return merchantCuisineMapper.selectPage(pageReqVO);
    }

    @Override
    public List<MerchantCuisineDO> getMerchantCuisineList(MerchantCuisinePageReqVO exportReqVO) {
        return merchantCuisineMapper.selectPage(exportReqVO).getList();
    }

    @Override
    public List<MerchantCuisineDO> getMerchantCuisineListByMerchantId(Long merchantId) {
        return merchantCuisineMapper.selectListByMerchantId(merchantId);
    }

    @Override
    public List<MerchantCuisineDO> getMerchantCuisineManageListByMerchantId(Long merchantId) {
        return merchantCuisineMapper.selectManageListByMerchantId(merchantId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchCreateMerchantCuisines(Long merchantId, List<Long> cuisineIds) {
        // 校验商家存在
        merchantService.validateMerchantExists(merchantId);
        
        for (Long cuisineId : cuisineIds) {
            // 校验菜系存在
            cuisineCategoryService.validateCuisineCategoryExists(cuisineId);
            
            // 检查是否已存在
            MerchantCuisineDO existing = merchantCuisineMapper.selectByMerchantIdAndCuisineId(merchantId, cuisineId);
            if (existing != null) {
                continue; // 已存在则跳过
            }
            
            // 创建关联
            MerchantCuisineDO merchantCuisine = new MerchantCuisineDO();
            merchantCuisine.setMerchantId(merchantId);
            merchantCuisine.setCuisineId(cuisineId);
            // 可以根据需要设置默认名称和其他属性
            merchantCuisine.setName("菜系" + cuisineId); // 临时名称，后续可修改
            merchantCuisine.setStatus(1); // 默认启用
            merchantCuisine.setSortOrder(0);
            
            merchantCuisineMapper.insert(merchantCuisine);
        }
        
        log.info("批量创建商家菜系关联：商家ID={}, 菜系数量={}", merchantId, cuisineIds.size());
    }

}