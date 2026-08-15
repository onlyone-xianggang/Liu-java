package cn.iocoder.yudao.module.takeout.dal.mysql.lunchbox;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lunchbox.LunchBoxDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface LunchBoxMapper extends BaseMapperX<LunchBoxDO> {

    default List<LunchBoxDO> selectListByMerchantId(Long merchantId) {
        return selectList(new LambdaQueryWrapperX<LunchBoxDO>()
                .eq(LunchBoxDO::getMerchantId, merchantId)
                .orderByAsc(LunchBoxDO::getSortOrder)
                .orderByDesc(LunchBoxDO::getId));
    }

    default List<LunchBoxDO> selectEnabledListByMerchantId(Long merchantId) {
        return selectList(new LambdaQueryWrapperX<LunchBoxDO>()
                .eq(LunchBoxDO::getMerchantId, merchantId)
                .eq(LunchBoxDO::getStatus, 1)
                .orderByAsc(LunchBoxDO::getSortOrder)
                .orderByDesc(LunchBoxDO::getId));
    }

}
