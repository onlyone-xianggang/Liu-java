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
        return displayImageMapper.selectListByMerchantIdAndStatus(merchantId, 1); // 只返回启用状态的图片
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateDisplayImages(Long merchantId, List<String> imageUrls) {
        // 先删除该商家的所有展示图片
        List<MerchantDisplayImageDO> existingImages = displayImageMapper.selectListByMerchantId(merchantId);
        for (MerchantDisplayImageDO existingImage : existingImages) {
            displayImageMapper.deleteById(existingImage.getId());
        }
        
        // 批量插入新的展示图片
        for (int i = 0; i < imageUrls.size(); i++) {
            String imageUrl = imageUrls.get(i);
            if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                MerchantDisplayImageDO displayImage = MerchantDisplayImageDO.builder()
                        .merchantId(merchantId)
                        .imageUrl(imageUrl.trim())
                        .imageType(i == 0 ? 1 : 2) // 第一张默认为营业执照，其他为店铺环境
                        .description(i == 0 ? "营业执照" : "店铺展示图片")
                        .sortOrder(i + 1)
                        .status(1)
                        .build();
                displayImageMapper.insert(displayImage);
            }
        }
        
        log.info("已更新商家{}的展示图片，共{}张", merchantId, imageUrls.size());
    }

}
