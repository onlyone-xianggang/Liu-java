package cn.iocoder.yudao.module.takeout.service.shopenv;

import cn.iocoder.yudao.module.takeout.dal.dataobject.shopenv.ShopEnvAlbumDO;

import java.util.List;

public interface ShopEnvAlbumService {

    Long submit(Long merchantId, List<String> title, List<String> img);

    ShopEnvAlbumDO getLatest(Long merchantId);

}
