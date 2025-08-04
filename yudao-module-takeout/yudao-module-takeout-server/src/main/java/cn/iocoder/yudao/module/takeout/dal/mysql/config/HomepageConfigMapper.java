package cn.iocoder.yudao.module.takeout.dal.mysql.config;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.admin.config.vo.HomepageConfigPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.config.HomepageConfigDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 首页配置 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface HomepageConfigMapper extends BaseMapperX<HomepageConfigDO> {

    default PageResult<HomepageConfigDO> selectPage(HomepageConfigPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<HomepageConfigDO>()
                .eqIfPresent(HomepageConfigDO::getMerchantId, reqVO.getMerchantId())
                .eqIfPresent(HomepageConfigDO::getConfigType, reqVO.getConfigType())
                .eqIfPresent(HomepageConfigDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(HomepageConfigDO::getCreateTime, reqVO.getCreateTime())
                .orderByAsc(HomepageConfigDO::getSortOrder)
                .orderByDesc(HomepageConfigDO::getCreateTime));
    }

    default List<HomepageConfigDO> selectListByMerchantIdAndType(Long merchantId, Integer configType) {
        return selectList(new LambdaQueryWrapperX<HomepageConfigDO>()
                .eq(HomepageConfigDO::getMerchantId, merchantId)
                .eqIfPresent(HomepageConfigDO::getConfigType, configType)
                .eq(HomepageConfigDO::getStatus, 1) // 只查询启用的配置
                .orderByAsc(HomepageConfigDO::getSortOrder)
                .orderByDesc(HomepageConfigDO::getCreateTime));
    }

    default List<HomepageConfigDO> selectActiveConfigsByType(Integer configType) {
        return selectList(new LambdaQueryWrapperX<HomepageConfigDO>()
                .eqIfPresent(HomepageConfigDO::getConfigType, configType)
                .eq(HomepageConfigDO::getStatus, 1) // 只查询启用的配置
                .orderByAsc(HomepageConfigDO::getSortOrder)
                .orderByDesc(HomepageConfigDO::getCreateTime));
    }

    default List<HomepageConfigDO> selectActiveConfigsByMerchant(Long merchantId) {
        return selectList(new LambdaQueryWrapperX<HomepageConfigDO>()
                .eq(HomepageConfigDO::getMerchantId, merchantId)
                .eq(HomepageConfigDO::getStatus, 1) // 只查询启用的配置
                .orderByAsc(HomepageConfigDO::getConfigType)
                .orderByAsc(HomepageConfigDO::getSortOrder)
                .orderByDesc(HomepageConfigDO::getCreateTime));
    }

}