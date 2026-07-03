package cn.iocoder.yudao.module.takeout.dal.mysql.merchant;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantCuisinePageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantCuisineDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 商家菜系关联 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface MerchantCuisineMapper extends BaseMapperX<MerchantCuisineDO> {

    default PageResult<MerchantCuisineDO> selectPage(MerchantCuisinePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MerchantCuisineDO>()
                .eqIfPresent(MerchantCuisineDO::getMerchantId, reqVO.getMerchantId())
                .eqIfPresent(MerchantCuisineDO::getCuisineId, reqVO.getCuisineId())
                .likeIfPresent(MerchantCuisineDO::getName, reqVO.getName())
                .eqIfPresent(MerchantCuisineDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(MerchantCuisineDO::getCreateTime, reqVO.getCreateTime())
                .orderByAsc(MerchantCuisineDO::getSortOrder)
                .orderByDesc(MerchantCuisineDO::getId));
    }

    default List<MerchantCuisineDO> selectListByMerchantId(Long merchantId) {
        return selectList(new LambdaQueryWrapperX<MerchantCuisineDO>()
                .eq(MerchantCuisineDO::getMerchantId, merchantId)
                .eq(MerchantCuisineDO::getStatus, 1) // 只查询启用的
                .orderByAsc(MerchantCuisineDO::getSortOrder));
    }

    default List<MerchantCuisineDO> selectManageListByMerchantId(Long merchantId) {
        return selectList(new LambdaQueryWrapperX<MerchantCuisineDO>()
                .eq(MerchantCuisineDO::getMerchantId, merchantId)
                .orderByAsc(MerchantCuisineDO::getSortOrder)
                .orderByDesc(MerchantCuisineDO::getId));
    }

    default MerchantCuisineDO selectByMerchantIdAndCuisineId(Long merchantId, Long cuisineId) {
        return selectOne(new LambdaQueryWrapperX<MerchantCuisineDO>()
                .eq(MerchantCuisineDO::getMerchantId, merchantId)
                .eq(MerchantCuisineDO::getCuisineId, cuisineId));
    }

    default MerchantCuisineDO selectByMerchantIdAndName(Long merchantId, String name) {
        return selectOne(new LambdaQueryWrapperX<MerchantCuisineDO>()
                .eq(MerchantCuisineDO::getMerchantId, merchantId)
                .eq(MerchantCuisineDO::getName, name));
    }

    default Long selectCountByMerchantId(Long merchantId) {
        return selectCount(MerchantCuisineDO::getMerchantId, merchantId);
    }

    default Long selectCountByCuisineId(Long cuisineId) {
        return selectCount(MerchantCuisineDO::getCuisineId, cuisineId);
    }

}