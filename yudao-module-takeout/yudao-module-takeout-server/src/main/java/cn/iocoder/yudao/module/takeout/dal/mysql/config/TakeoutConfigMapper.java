package cn.iocoder.yudao.module.takeout.dal.mysql.config;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.admin.config.vo.TakeoutConfigPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.config.TakeoutConfigDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TakeoutConfigMapper extends BaseMapperX<TakeoutConfigDO> {

    default PageResult<TakeoutConfigDO> selectPage(TakeoutConfigPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TakeoutConfigDO>()
                .eqIfPresent(TakeoutConfigDO::getMerchantId, reqVO.getMerchantId())
                .eqIfPresent(TakeoutConfigDO::getConfigKey, reqVO.getConfigKey())
                .eqIfPresent(TakeoutConfigDO::getStatus, reqVO.getStatus())
                .orderByDesc(TakeoutConfigDO::getId));
    }

    default TakeoutConfigDO selectByMerchantIdAndKey(Long merchantId, String configKey) {
        return selectOne(new LambdaQueryWrapperX<TakeoutConfigDO>()
                .eq(TakeoutConfigDO::getMerchantId, merchantId)
                .eq(TakeoutConfigDO::getConfigKey, configKey)
                .eq(TakeoutConfigDO::getStatus, 1)
                .orderByDesc(TakeoutConfigDO::getId)
                .last("LIMIT 1"));
    }

    default TakeoutConfigDO selectByMerchantIdAndKeyIgnoreStatus(Long merchantId, String configKey) {
        return selectOne(new LambdaQueryWrapperX<TakeoutConfigDO>()
                .eq(TakeoutConfigDO::getMerchantId, merchantId)
                .eq(TakeoutConfigDO::getConfigKey, configKey)
                .orderByDesc(TakeoutConfigDO::getId)
                .last("LIMIT 1"));
    }

    default List<TakeoutConfigDO> selectListByMerchantId(Long merchantId) {
        return selectList(new LambdaQueryWrapperX<TakeoutConfigDO>()
                .eq(TakeoutConfigDO::getMerchantId, merchantId)
                .eq(TakeoutConfigDO::getStatus, 1));
    }

}
