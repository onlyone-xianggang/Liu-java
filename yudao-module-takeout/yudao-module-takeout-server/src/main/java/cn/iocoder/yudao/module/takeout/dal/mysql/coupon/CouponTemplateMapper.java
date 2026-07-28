package cn.iocoder.yudao.module.takeout.dal.mysql.coupon;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.admin.coupon.vo.CouponTemplatePageReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.coupon.vo.AppCouponTemplatePageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.coupon.CouponTemplateDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;

@Mapper
public interface CouponTemplateMapper extends BaseMapperX<CouponTemplateDO> {

    default PageResult<CouponTemplateDO> selectAppPage(AppCouponTemplatePageReqVO reqVO) {
        LocalDateTime now = LocalDateTime.now();
        // 顾客端仅展示近 3 个月创建的模板（券实际发放仅通过抽奖）
        LocalDateTime threeMonthsAgo = now.minusMonths(3);
        return selectPage(reqVO, new LambdaQueryWrapperX<CouponTemplateDO>()
                .eqIfPresent(CouponTemplateDO::getMerchantId, reqVO.getMerchantId())
                .eqIfPresent(CouponTemplateDO::getType, reqVO.getType())
                .eq(CouponTemplateDO::getStatus, 1)
                .le(CouponTemplateDO::getStartTime, now)
                .ge(CouponTemplateDO::getEndTime, now)
                .ge(CouponTemplateDO::getCreateTime, threeMonthsAgo)
                .apply("received_count < total_count")
                .orderByDesc(CouponTemplateDO::getId));
    }

    default PageResult<CouponTemplateDO> selectPage(CouponTemplatePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CouponTemplateDO>()
                .eqIfPresent(CouponTemplateDO::getMerchantId, reqVO.getMerchantId())
                .likeIfPresent(CouponTemplateDO::getName, reqVO.getName())
                .eqIfPresent(CouponTemplateDO::getType, reqVO.getType())
                .eqIfPresent(CouponTemplateDO::getStatus, reqVO.getStatus())
                .orderByDesc(CouponTemplateDO::getId));
    }

}
