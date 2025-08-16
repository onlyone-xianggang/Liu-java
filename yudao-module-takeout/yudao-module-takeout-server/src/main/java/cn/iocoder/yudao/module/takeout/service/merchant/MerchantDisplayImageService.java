package cn.iocoder.yudao.module.takeout.service.merchant;

import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantDisplayImageDO;

import java.util.List;

/**
 * 商家展示图片 Service 接口
 *
 * @author 芋道源码
 */
public interface MerchantDisplayImageService {

    /**
     * 创建展示图片
     *
     * @param displayImage 展示图片信息
     * @return 展示图片ID
     */
    Long createDisplayImage(MerchantDisplayImageDO displayImage);

    /**
     * 更新展示图片
     *
     * @param displayImage 展示图片信息
     */
    void updateDisplayImage(MerchantDisplayImageDO displayImage);

    /**
     * 删除展示图片
     *
     * @param id 展示图片ID
     */
    void deleteDisplayImage(Long id);

    /**
     * 获取展示图片
     *
     * @param id 展示图片ID
     * @return 展示图片信息
     */
    MerchantDisplayImageDO getDisplayImage(Long id);

    /**
     * 根据商家ID获取展示图片列表
     *
     * @param merchantId 商家ID
     * @return 展示图片列表
     */
    List<MerchantDisplayImageDO> getDisplayImageListByMerchantId(Long merchantId);

    /**
     * 批量更新商家展示图片
     *
     * @param merchantId 商家ID
     * @param imageUrls 图片URL列表
     */
    void batchUpdateDisplayImages(Long merchantId, List<String> imageUrls);

}
