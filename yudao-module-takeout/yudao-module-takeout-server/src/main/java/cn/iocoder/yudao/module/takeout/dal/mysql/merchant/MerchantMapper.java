package cn.iocoder.yudao.module.takeout.dal.mysql.merchant;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 外卖商家 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface MerchantMapper extends BaseMapperX<MerchantDO> {

    default PageResult<MerchantDO> selectPage(MerchantPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MerchantDO>()
                .likeIfPresent(MerchantDO::getName, reqVO.getName())
                .eqIfPresent(MerchantDO::getBusinessStatus, reqVO.getBusinessStatus())
                .likeIfPresent(MerchantDO::getCity, reqVO.getCity())
                .likeIfPresent(MerchantDO::getDistrict, reqVO.getDistrict())
                .betweenIfPresent(MerchantDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(MerchantDO::getId));
    }

    default MerchantDO selectByName(String name) {
        return selectOne(MerchantDO::getName, name);
    }

    default java.util.List<MerchantDO> selectListByOwnerUserId(Long ownerUserId) {
        return selectList(new LambdaQueryWrapperX<MerchantDO>()
                .eq(MerchantDO::getOwnerUserId, ownerUserId)
                .orderByDesc(MerchantDO::getId));
    }

}