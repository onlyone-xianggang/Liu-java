package cn.iocoder.yudao.module.takeout.api.merchant;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.api.merchant.dto.MerchantRespDTO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;

/**
 * 外卖商家 API 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class MerchantApiImpl implements MerchantApi {

    @Resource
    private MerchantService merchantService;

    @Override
    public MerchantRespDTO getMerchant(Long id) {
        MerchantDO merchant = merchantService.getMerchant(id);
        return BeanUtils.toBean(merchant, MerchantRespDTO.class);
    }

    @Override
    public void validateMerchant(Long id) {
        merchantService.validateMerchantExists(id);
    }

}