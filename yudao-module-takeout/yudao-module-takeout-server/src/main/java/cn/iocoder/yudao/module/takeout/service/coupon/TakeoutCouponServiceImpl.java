package cn.iocoder.yudao.module.takeout.service.coupon;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.app.coupon.vo.*;
import cn.iocoder.yudao.module.takeout.dal.dataobject.coupon.CouponTemplateDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.coupon.UserCouponDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.coupon.CouponTemplateMapper;
import cn.iocoder.yudao.module.takeout.dal.mysql.coupon.UserCouponMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.*;

@Service
@Validated
@Slf4j
public class TakeoutCouponServiceImpl implements TakeoutCouponService {

    private static final Integer STATUS_UNUSED = 1;
    private static final Integer STATUS_USED = 2;

    @Resource
    private CouponTemplateMapper couponTemplateMapper;
    @Resource
    private UserCouponMapper userCouponMapper;

    @Override
    public PageResult<AppCouponTemplateRespVO> getTemplatePage(AppCouponTemplatePageReqVO pageReqVO) {
        PageResult<CouponTemplateDO> page = couponTemplateMapper.selectAppPage(pageReqVO);
        return BeanUtils.toBean(page, AppCouponTemplateRespVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean receiveCoupon(Long userId, Long templateId) {
        CouponTemplateDO template = couponTemplateMapper.selectById(templateId);
        if (template == null || template.getStatus() == null || template.getStatus() != 1) {
            throw exception(COUPON_TEMPLATE_NOT_EXISTS);
        }
        LocalDateTime now = LocalDateTime.now();
        if (template.getStartTime().isAfter(now) || template.getEndTime().isBefore(now)) {
            throw exception(COUPON_TEMPLATE_NOT_EXISTS);
        }
        if (template.getReceivedCount() >= template.getTotalCount()) {
            throw exception(COUPON_TEMPLATE_SOLD_OUT);
        }
        int maxReceive = template.getMaxReceiveCount() != null ? template.getMaxReceiveCount() : 1;
        Long received = userCouponMapper.selectCountByUserAndTemplate(userId, templateId);
        if (received >= maxReceive) {
            throw exception(COUPON_RECEIVE_LIMIT);
        }

        UserCouponDO userCoupon = UserCouponDO.builder()
                .userId(userId)
                .templateId(templateId)
                .merchantId(template.getMerchantId())
                .name(template.getName())
                .description(template.getDescription() != null ? template.getDescription() : "")
                .type(template.getType())
                .value(template.getValue())
                .minAmount(template.getMinAmount())
                .maxAmount(template.getMaxAmount())
                .status(STATUS_UNUSED)
                .startDate(LocalDate.now())
                .expireDate(LocalDate.now().plusDays(template.getValidDays()))
                .build();
        userCouponMapper.insert(userCoupon);

        CouponTemplateDO updateTemplate = new CouponTemplateDO();
        updateTemplate.setId(templateId);
        updateTemplate.setReceivedCount(template.getReceivedCount() + 1);
        couponTemplateMapper.updateById(updateTemplate);
        return true;
    }

    @Override
    public PageResult<AppUserCouponRespVO> getMyCouponPage(Long userId, AppUserCouponPageReqVO pageReqVO) {
        PageResult<UserCouponDO> page = userCouponMapper.selectPageByUser(userId, pageReqVO);
        List<AppUserCouponRespVO> list = page.getList().stream().map(this::buildUserCouponRespVO).toList();
        return new PageResult<>(list, page.getTotal());
    }

    @Override
    public List<AppUserCouponRespVO> getAvailableCoupons(Long userId, Long merchantId, Integer amount) {
        LocalDate today = LocalDate.now();
        return userCouponMapper.selectListByUserId(userId).stream()
                .filter(coupon -> STATUS_UNUSED.equals(coupon.getStatus()))
                .filter(coupon -> !coupon.getExpireDate().isBefore(today))
                .filter(coupon -> merchantId == null || coupon.getMerchantId() == null
                        || coupon.getMerchantId().equals(merchantId))
                .filter(coupon -> amount == null || coupon.getMinAmount() == null || amount >= coupon.getMinAmount())
                .map(this::buildUserCouponRespVO)
                .sorted((c1, c2) -> Integer.compare(calcDiscountAmount(toUserCoupon(c2), amount != null ? amount : 0),
                        calcDiscountAmount(toUserCoupon(c1), amount != null ? amount : 0)))
                .toList();
    }

    @Override
    public Map<String, Long> getMyCouponCount(Long userId) {
        List<UserCouponDO> userCoupons = userCouponMapper.selectListByUserId(userId);
        LocalDate today = LocalDate.now();
        long totalCount = userCoupons.size();
        long unusedCount = userCoupons.stream()
                .filter(coupon -> STATUS_UNUSED.equals(coupon.getStatus()))
                .filter(coupon -> !coupon.getExpireDate().isBefore(today))
                .count();
        long usedCount = userCoupons.stream()
                .filter(coupon -> STATUS_USED.equals(coupon.getStatus()))
                .count();
        long expiredCount = userCoupons.stream()
                .filter(coupon -> STATUS_UNUSED.equals(coupon.getStatus()) && coupon.getExpireDate().isBefore(today))
                .count();
        Map<String, Long> countMap = new HashMap<>();
        countMap.put("total", totalCount);
        countMap.put("unused", unusedCount);
        countMap.put("used", usedCount);
        countMap.put("expired", expiredCount);
        return countMap;
    }

    @Override
    public AppCouponCheckRespVO checkCouponUsable(Long userId, Long couponId, Long merchantId, Integer amount) {
        AppCouponCheckRespVO checkResult = new AppCouponCheckRespVO();
        checkResult.setCouponId(couponId);
        UserCouponDO coupon = userCouponMapper.selectByUserAndId(userId, couponId);
        if (coupon == null) {
            checkResult.setUsable(false);
            checkResult.setMessage("优惠券不存在");
            return checkResult;
        }
        String message = validateCouponMessage(coupon, merchantId, amount);
        if (message != null) {
            checkResult.setUsable(false);
            checkResult.setMessage(message);
            return checkResult;
        }
        checkResult.setUsable(true);
        checkResult.setMessage("可以使用");
        checkResult.setDiscountAmount(calcDiscountAmount(coupon, amount));
        return checkResult;
    }

    @Override
    public int calcDiscountAmount(UserCouponDO coupon, int orderAmount) {
        if (coupon.getType() == null || orderAmount <= 0) {
            return 0;
        }
        if (coupon.getType() == 1) {
            int discountAmount = orderAmount - (orderAmount * coupon.getValue() / 100);
            if (coupon.getMaxAmount() != null && discountAmount > coupon.getMaxAmount()) {
                discountAmount = coupon.getMaxAmount();
            }
            return Math.max(discountAmount, 0);
        }
        if (coupon.getType() == 2) {
            return Math.min(coupon.getValue(), orderAmount);
        }
        return 0;
    }

    @Override
    public UserCouponDO validateAndGetUsableCoupon(Long userId, Long couponId, Long merchantId, int orderAmount) {
        UserCouponDO coupon = userCouponMapper.selectByUserAndId(userId, couponId);
        if (coupon == null) {
            throw exception(USER_COUPON_NOT_EXISTS);
        }
        String message = validateCouponMessage(coupon, merchantId, orderAmount);
        if (message != null) {
            throw exception(COUPON_NOT_USABLE);
        }
        return coupon;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markCouponUsed(Long userId, Long couponId, Long orderId) {
        UserCouponDO coupon = userCouponMapper.selectByUserAndId(userId, couponId);
        if (coupon == null) {
            throw exception(USER_COUPON_NOT_EXISTS);
        }
        UserCouponDO update = new UserCouponDO();
        update.setId(couponId);
        update.setStatus(STATUS_USED);
        update.setUsedTime(LocalDateTime.now());
        update.setUsedOrderId(orderId);
        userCouponMapper.updateById(update);

        CouponTemplateDO template = couponTemplateMapper.selectById(coupon.getTemplateId());
        if (template != null) {
            CouponTemplateDO updateTemplate = new CouponTemplateDO();
            updateTemplate.setId(template.getId());
            updateTemplate.setUsedCount((template.getUsedCount() != null ? template.getUsedCount() : 0) + 1);
            couponTemplateMapper.updateById(updateTemplate);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreCouponOnCancel(Long userId, Long orderId, Long couponId) {
        if (couponId == null || orderId == null) {
            return;
        }
        UserCouponDO coupon = userCouponMapper.selectByUserAndId(userId, couponId);
        if (coupon == null || !STATUS_USED.equals(coupon.getStatus())) {
            return;
        }
        if (coupon.getUsedOrderId() == null || !coupon.getUsedOrderId().equals(orderId)) {
            return;
        }
        UserCouponDO update = new UserCouponDO();
        update.setId(couponId);
        update.setStatus(STATUS_UNUSED);
        update.setUsedTime(null);
        update.setUsedOrderId(null);
        userCouponMapper.updateById(update);

        CouponTemplateDO template = couponTemplateMapper.selectById(coupon.getTemplateId());
        if (template != null && template.getUsedCount() != null && template.getUsedCount() > 0) {
            CouponTemplateDO updateTemplate = new CouponTemplateDO();
            updateTemplate.setId(template.getId());
            updateTemplate.setUsedCount(template.getUsedCount() - 1);
            couponTemplateMapper.updateById(updateTemplate);
        }
    }

    private String validateCouponMessage(UserCouponDO coupon, Long merchantId, Integer amount) {
        if (!STATUS_UNUSED.equals(coupon.getStatus())) {
            return "优惠券已使用或已过期";
        }
        if (coupon.getExpireDate().isBefore(LocalDate.now())) {
            return "优惠券已过期";
        }
        if (coupon.getMerchantId() != null && merchantId != null && !coupon.getMerchantId().equals(merchantId)) {
            return "优惠券不适用于该商家";
        }
        if (amount != null && coupon.getMinAmount() != null && amount < coupon.getMinAmount()) {
            return String.format("订单金额需满%d分才可使用", coupon.getMinAmount());
        }
        return null;
    }

    private AppUserCouponRespVO buildUserCouponRespVO(UserCouponDO userCoupon) {
        AppUserCouponRespVO respVO = BeanUtils.toBean(userCoupon, AppUserCouponRespVO.class);
        LocalDate today = LocalDate.now();
        if (STATUS_USED.equals(userCoupon.getStatus())) {
            respVO.setStatusName("已使用");
        } else if (userCoupon.getExpireDate().isBefore(today)) {
            respVO.setStatusName("已过期");
            respVO.setStatus(3);
        } else {
            respVO.setStatusName("未使用");
        }
        if (userCoupon.getType() != null) {
            respVO.setTypeName(switch (userCoupon.getType()) {
                case 1 -> "折扣券";
                case 2 -> "满减券";
                case 3 -> "礼品券";
                default -> "未知";
            });
        }
        if (userCoupon.getExpireDate().isAfter(today)) {
            respVO.setDaysLeft((int) today.until(userCoupon.getExpireDate()).getDays());
        } else {
            respVO.setDaysLeft(0);
        }
        return respVO;
    }

    private UserCouponDO toUserCoupon(AppUserCouponRespVO vo) {
        return BeanUtils.toBean(vo, UserCouponDO.class);
    }

}
