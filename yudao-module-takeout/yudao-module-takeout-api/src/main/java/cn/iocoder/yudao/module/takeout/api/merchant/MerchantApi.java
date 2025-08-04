package cn.iocoder.yudao.module.takeout.api.merchant;

import cn.iocoder.yudao.module.takeout.api.merchant.dto.MerchantRespDTO;

/**
 * 外卖商家 API 接口
 *
 * @author 芋道源码
 */
public interface MerchantApi {

    /**
     * 获得商家信息
     *
     * @param id 商家编号
     * @return 商家信息
     */
    MerchantRespDTO getMerchant(Long id);

    /**
     * 校验商家是否存在
     *
     * @param id 商家编号
     */
    void validateMerchant(Long id);

}