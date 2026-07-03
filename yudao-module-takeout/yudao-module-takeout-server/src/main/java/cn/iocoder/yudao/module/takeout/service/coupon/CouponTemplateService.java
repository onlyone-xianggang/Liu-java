package cn.iocoder.yudao.module.takeout.service.coupon;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.coupon.vo.CouponTemplatePageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.coupon.vo.CouponTemplateSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.coupon.CouponTemplateDO;
import jakarta.validation.Valid;

public interface CouponTemplateService {

    Long createCouponTemplate(@Valid CouponTemplateSaveReqVO createReqVO);

    void updateCouponTemplate(@Valid CouponTemplateSaveReqVO updateReqVO);

    void deleteCouponTemplate(Long id);

    CouponTemplateDO getCouponTemplate(Long id);

    PageResult<CouponTemplateDO> getCouponTemplatePage(CouponTemplatePageReqVO pageReqVO);

    void updateCouponTemplateStatus(Long id, Integer status);

}
