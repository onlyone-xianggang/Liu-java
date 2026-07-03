package cn.iocoder.yudao.module.takeout.dal.mysql.ingredient;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.dal.dataobject.ingredient.IngredientDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface IngredientMapper extends BaseMapperX<IngredientDO> {

    default List<IngredientDO> selectListByMerchantId(Long merchantId) {
        return selectList(new LambdaQueryWrapperX<IngredientDO>()
                .eq(IngredientDO::getMerchantId, merchantId)
                .eq(IngredientDO::getStatus, 1)
                .orderByAsc(IngredientDO::getSortOrder));
    }

}
