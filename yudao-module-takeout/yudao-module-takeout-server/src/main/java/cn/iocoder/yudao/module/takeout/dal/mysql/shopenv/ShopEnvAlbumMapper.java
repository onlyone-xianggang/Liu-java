package cn.iocoder.yudao.module.takeout.dal.mysql.shopenv;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.dal.dataobject.shopenv.ShopEnvAlbumDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ShopEnvAlbumMapper extends BaseMapperX<ShopEnvAlbumDO> {

    default ShopEnvAlbumDO selectLatestByMerchantId(Long merchantId) {
        return selectOne(new LambdaQueryWrapperX<ShopEnvAlbumDO>()
                .eq(ShopEnvAlbumDO::getMerchantId, merchantId)
                .eq(ShopEnvAlbumDO::getStatus, 1)
                .orderByDesc(ShopEnvAlbumDO::getId)
                .last("LIMIT 1"));
    }

}
