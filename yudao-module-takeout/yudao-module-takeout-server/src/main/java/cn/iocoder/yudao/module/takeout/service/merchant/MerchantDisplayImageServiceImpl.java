package cn.iocoder.yudao.module.takeout.service.merchant;

import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantDisplayImageDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.merchant.MerchantDisplayImageMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * 商家展示图片 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class MerchantDisplayImageServiceImpl implements MerchantDisplayImageService {

    @Resource
    private MerchantDisplayImageMapper displayImageMapper;

    @Override
    public Long createDisplayImage(MerchantDisplayImageDO displayImage) {
        displayImageMapper.insert(displayImage);
        return displayImage.getId();
    }

    @Override
    public void updateDisplayImage(MerchantDisplayImageDO displayImage) {
        displayImageMapper.updateById(displayImage);
    }

    @Override
    public void deleteDisplayImage(Long id) {
        displayImageMapper.deleteById(id);
    }

    @Override
    public MerchantDisplayImageDO getDisplayImage(Long id) {
        return displayImageMapper.selectById(id);
    }

    @Override
    public List<MerchantDisplayImageDO> getDisplayImageListByMerchantId(Long merchantId) {
        // 仅返回营业执照（image_type=1）；店铺环境改走 shop-env-album
        return displayImageMapper.selectListByMerchantIdAndStatusAndType(merchantId, 1, 1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateDisplayImages(Long merchantId, List<String> imageUrls) {
        // 仅替换营业执照；清理旧环境图（type=2）避免双写
        List<MerchantDisplayImageDO> existingImages = displayImageMapper.selectListByMerchantId(merchantId);
        for (MerchantDisplayImageDO existingImage : existingImages) {
            displayImageMapper.deleteById(existingImage.getId());
        }

        for (int i = 0; i < imageUrls.size(); i++) {
            String imageUrl = imageUrls.get(i);
            if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                MerchantDisplayImageDO displayImage = MerchantDisplayImageDO.builder()
                        .merchantId(merchantId)
                        .imageUrl(imageUrl.trim())
                        .imageType(1)
                        .description("营业执照")
                        .sortOrder(i + 1)
                        .status(1)
                        .build();
                displayImageMapper.insert(displayImage);
            }
        }

        log.info("已更新商家{}的营业执照图片，共{}张", merchantId, imageUrls.size());
    }

}
