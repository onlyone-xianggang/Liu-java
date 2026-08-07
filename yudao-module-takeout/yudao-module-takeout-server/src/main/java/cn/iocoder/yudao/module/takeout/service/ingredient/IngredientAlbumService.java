package cn.iocoder.yudao.module.takeout.service.ingredient;

import cn.iocoder.yudao.module.takeout.dal.dataobject.ingredient.IngredientAlbumDO;

import java.util.List;

public interface IngredientAlbumService {

    Long submit(Long merchantId, List<String> title, List<String> img);

    IngredientAlbumDO getLatest(Long merchantId);

}
