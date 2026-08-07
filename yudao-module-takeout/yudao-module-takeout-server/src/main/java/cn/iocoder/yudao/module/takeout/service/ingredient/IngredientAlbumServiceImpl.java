package cn.iocoder.yudao.module.takeout.service.ingredient;

import cn.iocoder.yudao.module.takeout.dal.dataobject.ingredient.IngredientAlbumDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.ingredient.IngredientAlbumMapper;
import cn.iocoder.yudao.module.takeout.service.album.AlbumSubmitHelper;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class IngredientAlbumServiceImpl implements IngredientAlbumService {

    @Resource
    private IngredientAlbumMapper ingredientAlbumMapper;

    @Resource
    private MerchantService merchantService;

    @Override
    public Long submit(Long merchantId, List<String> title, List<String> img) {
        merchantService.validateMerchantExists(merchantId);
        List<String> titles = AlbumSubmitHelper.normalize(title);
        List<String> images = AlbumSubmitHelper.normalize(img);
        AlbumSubmitHelper.validatePairs(titles, images);

        IngredientAlbumDO row = IngredientAlbumDO.builder()
                .merchantId(merchantId)
                .titles(titles)
                .images(images)
                .status(1)
                .build();
        ingredientAlbumMapper.insert(row);
        return row.getId();
    }

    @Override
    public IngredientAlbumDO getLatest(Long merchantId) {
        return ingredientAlbumMapper.selectLatestByMerchantId(merchantId);
    }

}
