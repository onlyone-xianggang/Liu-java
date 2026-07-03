package cn.iocoder.yudao.module.takeout.service.coupon;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.coupon.vo.CouponTemplatePageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.coupon.vo.CouponTemplateSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.coupon.CouponTemplateDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.coupon.CouponTemplateMapper;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.COUPON_TEMPLATE_NOT_EXISTS;

@Service
@Validated
@Slf4j
public class CouponTemplateServiceImpl implements CouponTemplateService {

    @Resource
    private CouponTemplateMapper couponTemplateMapper;
    @Resource
    private MerchantService merchantService;

    @Override
    public Long createCouponTemplate(CouponTemplateSaveReqVO createReqVO) {
        merchantService.validateMerchantExists(createReqVO.getMerchantId());
        CouponTemplateDO template = BeanUtils.toBean(createReqVO, CouponTemplateDO.class);
        if (template.getReceivedCount() == null) {
            template.setReceivedCount(0);
        }
        if (template.getUsedCount() == null) {
            template.setUsedCount(0);
        }
        if (template.getMaxReceiveCount() == null) {
            template.setMaxReceiveCount(1);
        }
        if (template.getApplicableScope() == null) {
            template.setApplicableScope(1);
        }
        if (template.getStatus() == null) {
            template.setStatus(1);
        }
        if (template.getMinAmount() == null) {
            template.setMinAmount(0);
        }
        couponTemplateMapper.insert(template);
        return template.getId();
    }

    @Override
    public void updateCouponTemplate(CouponTemplateSaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        merchantService.validateMerchantExists(updateReqVO.getMerchantId());
        CouponTemplateDO updateObj = BeanUtils.toBean(updateReqVO, CouponTemplateDO.class);
        couponTemplateMapper.updateById(updateObj);
    }

    @Override
    public void deleteCouponTemplate(Long id) {
        validateExists(id);
        couponTemplateMapper.deleteById(id);
    }

    @Override
    public CouponTemplateDO getCouponTemplate(Long id) {
        CouponTemplateDO template = couponTemplateMapper.selectById(id);
        if (template == null) {
            throw exception(COUPON_TEMPLATE_NOT_EXISTS);
        }
        return template;
    }

    @Override
    public PageResult<CouponTemplateDO> getCouponTemplatePage(CouponTemplatePageReqVO pageReqVO) {
        return couponTemplateMapper.selectPage(pageReqVO);
    }

    @Override
    public void updateCouponTemplateStatus(Long id, Integer status) {
        validateExists(id);
        CouponTemplateDO updateObj = new CouponTemplateDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        couponTemplateMapper.updateById(updateObj);
    }

    private void validateExists(Long id) {
        if (couponTemplateMapper.selectById(id) == null) {
            throw exception(COUPON_TEMPLATE_NOT_EXISTS);
        }
    }

}
