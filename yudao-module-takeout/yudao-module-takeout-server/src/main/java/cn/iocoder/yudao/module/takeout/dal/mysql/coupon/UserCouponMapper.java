package cn.iocoder.yudao.module.takeout.dal.mysql.coupon;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.app.coupon.vo.AppUserCouponPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.coupon.UserCouponDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UserCouponMapper extends BaseMapperX<UserCouponDO> {

    default PageResult<UserCouponDO> selectPageByUser(Long userId, AppUserCouponPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<UserCouponDO>()
                .eq(UserCouponDO::getUserId, userId)
                .eqIfPresent(UserCouponDO::getStatus, reqVO.getStatus())
                .eqIfPresent(UserCouponDO::getMerchantId, reqVO.getMerchantId())
                .orderByDesc(UserCouponDO::getId));
    }

    default List<UserCouponDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<UserCouponDO>()
                .eq(UserCouponDO::getUserId, userId)
                .orderByDesc(UserCouponDO::getId));
    }

    default Long selectCountByUserAndTemplate(Long userId, Long templateId) {
        return selectCount(new LambdaQueryWrapperX<UserCouponDO>()
                .eq(UserCouponDO::getUserId, userId)
                .eq(UserCouponDO::getTemplateId, templateId));
    }

    default UserCouponDO selectByUserAndId(Long userId, Long id) {
        return selectOne(new LambdaQueryWrapperX<UserCouponDO>()
                .eq(UserCouponDO::getUserId, userId)
                .eq(UserCouponDO::getId, id));
    }

}
