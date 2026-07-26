package cn.iocoder.yudao.module.takeout.service.merchant;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.enums.MemberTypeEnum;
import cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.merchant.MerchantMapper;
import cn.iocoder.yudao.module.takeout.framework.staff.TakeoutMemberTypeHelper;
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

    @Resource
    private TakeoutMemberTypeHelper memberTypeHelper;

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

    @Override
    public List<MerchantDO> getMerchantsByOwnerUserId(Long ownerUserId) {
        if (ownerUserId == null) {
            return List.of();
        }
        return merchantMapper.selectListByOwnerUserId(ownerUserId);
    }

    @Override
    public void validateMerchantOwner(Long merchantId, Long userId) {
        MerchantDO merchant = getMerchant(merchantId);
        if (merchant == null) {
            throw exception(MERCHANT_NOT_EXISTS);
        }
        if (merchant.getOwnerUserId() != null) {
            if (!merchant.getOwnerUserId().equals(userId)) {
                throw exception(MERCHANT_NOT_OWNER);
            }
            return;
        }
        // 历史未绑定数据：店主角色首次操作时自动认领，避免演示环境全挂
        if (!MemberTypeEnum.isOwner(memberTypeHelper.getMemberType(userId))) {
            throw exception(MERCHANT_NOT_OWNER);
        }
        MerchantDO claim = new MerchantDO();
        claim.setId(merchantId);
        claim.setOwnerUserId(userId);
        merchantMapper.updateById(claim);
        log.info("商家自动认领成功，merchantId={}, ownerUserId={}", merchantId, userId);
    }

    @Override
    public void updateBusinessStatus(Long merchantId, Integer status) {
        // 校验商家是否存在
        validateMerchantExists(merchantId);
        
        // 更新营业状态
        MerchantDO merchant = new MerchantDO();
        merchant.setId(merchantId);
        merchant.setBusinessStatus(status);
        merchantMapper.updateById(merchant);
        
        log.info("商家营业状态更新成功，merchantId: {}, status: {}", merchantId, status);
    }

}
