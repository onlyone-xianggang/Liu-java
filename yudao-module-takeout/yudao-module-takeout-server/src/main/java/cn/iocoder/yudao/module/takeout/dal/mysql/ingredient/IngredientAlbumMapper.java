package cn.iocoder.yudao.module.takeout.dal.mysql.ingredient;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.dal.dataobject.ingredient.IngredientAlbumDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IngredientAlbumMapper extends BaseMapperX<IngredientAlbumDO> {

    default IngredientAlbumDO selectLatestByMerchantId(Long merchantId) {
        return selectOne(new LambdaQueryWrapperX<IngredientAlbumDO>()
                .eq(IngredientAlbumDO::getMerchantId, merchantId)
                .eq(IngredientAlbumDO::getStatus, 1)
                .orderByDesc(IngredientAlbumDO::getId)
                .last("LIMIT 1"));
    }

}
