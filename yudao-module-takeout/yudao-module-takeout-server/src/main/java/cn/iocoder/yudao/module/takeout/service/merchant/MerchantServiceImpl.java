package cn.iocoder.yudao.module.takeout.service.merchant;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.merchant.MerchantMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.*;

/**
 * 外卖商家 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class MerchantServiceImpl implements MerchantService {

    @Resource
    private MerchantMapper merchantMapper;

    @Override
    public Long createMerchant(@Valid MerchantSaveReqVO createReqVO) {
        // 校验商家名称唯一
        validateMerchantNameUnique(null, createReqVO.getName());
        
        // 插入
        MerchantDO merchant = BeanUtils.toBean(createReqVO, MerchantDO.class);
        merchantMapper.insert(merchant);
        // 返回
        return merchant.getId();
    }

    @Override
    public void updateMerchant(@Valid MerchantSaveReqVO updateReqVO) {
        // 校验存在
        validateMerchantExists(updateReqVO.getId());
        // 校验商家名称唯一
        validateMerchantNameUnique(updateReqVO.getId(), updateReqVO.getName());
        
        // 更新
        MerchantDO updateObj = BeanUtils.toBean(updateReqVO, MerchantDO.class);
        merchantMapper.updateById(updateObj);
    }

    @Override
    public void deleteMerchant(Long id) {
        // 校验存在
        validateMerchantExists(id);
        // 删除
        merchantMapper.deleteById(id);
    }

    private void validateMerchantNameUnique(Long id, String name) {
        MerchantDO merchant = merchantMapper.selectByName(name);
        if (merchant == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的商家
        if (id == null) {
            throw exception(MERCHANT_NAME_DUPLICATE);
        }
        if (!merchant.getId().equals(id)) {
            throw exception(MERCHANT_NAME_DUPLICATE);
        }
    }

    @Override
    public void validateMerchantExists(Long id) {
        if (merchantMapper.selectById(id) == null) {
            throw exception(MERCHANT_NOT_EXISTS);
        }
    }

    @Override
    public MerchantDO getMerchant(Long id) {
        return merchantMapper.selectById(id);
    }

    @Override
    public PageResult<MerchantDO> getMerchantPage(MerchantPageReqVO pageReqVO) {
        return merchantMapper.selectPage(pageReqVO);
    }

    @Override
    public List<MerchantDO> getMerchantList(MerchantPageReqVO exportReqVO) {
        return merchantMapper.selectPage(exportReqVO).getList();
    }

    @Override
    public List<MerchantDO> getMerchantList() {
        return merchantMapper.selectList();
    }

}
