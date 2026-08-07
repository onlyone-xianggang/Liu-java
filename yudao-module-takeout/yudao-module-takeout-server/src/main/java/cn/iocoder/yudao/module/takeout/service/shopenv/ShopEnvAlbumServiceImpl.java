package cn.iocoder.yudao.module.takeout.service.shopenv;

import cn.iocoder.yudao.module.takeout.dal.dataobject.shopenv.ShopEnvAlbumDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.shopenv.ShopEnvAlbumMapper;
import cn.iocoder.yudao.module.takeout.service.album.AlbumSubmitHelper;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class ShopEnvAlbumServiceImpl implements ShopEnvAlbumService {

    @Resource
    private ShopEnvAlbumMapper shopEnvAlbumMapper;

    @Resource
    private MerchantService merchantService;

    @Override
    public Long submit(Long merchantId, List<String> title, List<String> img) {
        merchantService.validateMerchantExists(merchantId);
        List<String> titles = AlbumSubmitHelper.normalize(title);
        List<String> images = AlbumSubmitHelper.normalize(img);
        AlbumSubmitHelper.validatePairs(titles, images);

        ShopEnvAlbumDO row = ShopEnvAlbumDO.builder()
                .merchantId(merchantId)
                .titles(titles)
                .images(images)
                .status(1)
                .build();
        shopEnvAlbumMapper.insert(row);
        return row.getId();
    }

    @Override
    public ShopEnvAlbumDO getLatest(Long merchantId) {
        return shopEnvAlbumMapper.selectLatestByMerchantId(merchantId);
    }

}
