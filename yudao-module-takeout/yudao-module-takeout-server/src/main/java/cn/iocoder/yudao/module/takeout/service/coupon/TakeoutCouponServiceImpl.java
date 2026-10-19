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
    /** 抽奖直发券无模板，占位 template_id */
    public static final Long LOTTERY_TEMPLATE_ID = 0L;
    private static final int CASH_VALID_HOURS = 24;
    private static final int COUPON_VALID_HOURS = 72;
    private static final int GIFT_VALID_HOURS = 72;
    /** 已使用/已过期列表保留天数（720 小时） */
    public static final int INVALID_RETENTION_DAYS = 30;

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
    @Transactional(rollbackFor = Exception.class)
    public Long grantLotteryPrizeCard(Long userId, String prizeType, String prizeName,
                                      Integer prizeValue, Long lotteryRecordId) {
        if (userId == null || prizeType == null) {
            return null;
        }
        Integer type;
        Integer value;
        int validHours;
        String name;
        String text = prizeName != null ? prizeName : "";
        switch (prizeType.toUpperCase()) {
            case "CASH" -> {
                type = 2; // 结算：原价减面值（分）
                value = prizeValue != null && prizeValue > 0 ? prizeValue : 1200;
                validHours = CASH_VALID_HOURS;
                name = "现金卷";
            }
            case "COUPON" -> {
                type = 1; // 结算：原价 × (value/100)
                value = prizeValue != null && prizeValue > 0 ? prizeValue : 95;
                validHours = COUPON_VALID_HOURS;
                name = "折扣卷";
            }
            case "GIFT" -> {
                type = 3; // 随餐礼品，金额抵扣为 0
                value = 0;
                validHours = GIFT_VALID_HOURS;
                name = "礼品卷";
            }
            default -> {
                return null;
            }
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expireAt = now.plusHours(validHours);
        String description = text;
        if (lotteryRecordId != null) {
            description = text + "|lotteryRecordId=" + lotteryRecordId;
        }
        UserCouponDO userCoupon = UserCouponDO.builder()
                .userId(userId)
                .templateId(LOTTERY_TEMPLATE_ID)
                .merchantId(null)
                .name(name)
                .description(description)
                .type(type)
                .value(value)
                .minAmount(0)
                .maxAmount(null)
                .status(STATUS_UNUSED)
                .startDate(now.toLocalDate())
                .expireDate(expireAt.toLocalDate())
                .build();
        userCouponMapper.insert(userCoupon);
        log.info("[grantLotteryPrizeCard] userId={} type={} value={} couponId={} expire={}",
                userId, prizeType, value, userCoupon.getId(), expireAt);
        return userCoupon.getId();
    }

    @Override
    public PageResult<AppUserCouponRespVO> getMyCouponPage(Long userId, AppUserCouponPageReqVO pageReqVO) {
        PageResult<UserCouponDO> page = userCouponMapper.selectPageByUser(userId, pageReqVO);
        List<AppUserCouponRespVO> list = page.getList().stream().map(this::buildUserCouponRespVO).toList();
        return new PageResult<>(list, page.getTotal());
    }

    @Override
    public PageResult<AppUserCouponRespVO> getMyValidCoupons(Long userId, AppUserCouponPageReqVO pageReqVO) {
        LocalDate today = LocalDate.now();
        List<AppUserCouponRespVO> all = userCouponMapper.selectListByUserId(userId).stream()
                .filter(c -> STATUS_UNUSED.equals(c.getStatus()))
                .filter(c -> c.getExpireDate() != null && !c.getExpireDate().isBefore(today))
                .map(this::buildUserCouponRespVO)
                .toList();
        return pageList(all, pageReqVO);
    }

    @Override
    public PageResult<AppUserCouponRespVO> getMyInvalidCoupons(Long userId, AppUserCouponPageReqVO pageReqVO) {
        LocalDate today = LocalDate.now();
        LocalDate retainFrom = today.minusDays(INVALID_RETENTION_DAYS);
        LocalDateTime retainFromTime = retainFrom.atStartOfDay();
        List<AppUserCouponRespVO> all = userCouponMapper.selectListByUserId(userId).stream()
                .filter(c -> isInvalidWithinRetention(c, today, retainFrom, retainFromTime))
                .map(this::buildUserCouponRespVO)
                .toList();
        return pageList(all, pageReqVO);
    }

    private boolean isInvalidWithinRetention(UserCouponDO c, LocalDate today,
                                             LocalDate retainFrom, LocalDateTime retainFromTime) {
        if (STATUS_USED.equals(c.getStatus())) {
            LocalDateTime usedAt = c.getUsedTime() != null ? c.getUsedTime() : c.getUpdateTime();
            if (usedAt == null) {
                usedAt = c.getCreateTime();
            }
            return usedAt != null && !usedAt.isBefore(retainFromTime);
        }
        // 未使用但已过期：过期日起 30 天内仍展示
        if (STATUS_UNUSED.equals(c.getStatus())
                && c.getExpireDate() != null
                && c.getExpireDate().isBefore(today)
                && !c.getExpireDate().isBefore(retainFrom)) {
            return true;
        }
        return false;
    }

    private PageResult<AppUserCouponRespVO> pageList(List<AppUserCouponRespVO> all,
                                                     AppUserCouponPageReqVO pageReqVO) {
        int pageNo = pageReqVO.getPageNo() != null && pageReqVO.getPageNo() > 0 ? pageReqVO.getPageNo() : 1;
        int pageSize = pageReqVO.getPageSize() != null && pageReqVO.getPageSize() > 0 ? pageReqVO.getPageSize() : 10;
        int from = Math.min((pageNo - 1) * pageSize, all.size());
        int to = Math.min(from + pageSize, all.size());
        return new PageResult<>(all.subList(from, to), (long) all.size());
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

        if (coupon.getTemplateId() != null && coupon.getTemplateId() > 0) {
            CouponTemplateDO template = couponTemplateMapper.selectById(coupon.getTemplateId());
            if (template != null) {
                CouponTemplateDO updateTemplate = new CouponTemplateDO();
                updateTemplate.setId(template.getId());
                updateTemplate.setUsedCount((template.getUsedCount() != null ? template.getUsedCount() : 0) + 1);
                couponTemplateMapper.updateById(updateTemplate);
            }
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

        if (coupon.getTemplateId() != null && coupon.getTemplateId() > 0) {
            CouponTemplateDO template = couponTemplateMapper.selectById(coupon.getTemplateId());
            if (template != null && template.getUsedCount() != null && template.getUsedCount() > 0) {
                CouponTemplateDO updateTemplate = new CouponTemplateDO();
                updateTemplate.setId(template.getId());
                updateTemplate.setUsedCount(template.getUsedCount() - 1);
                couponTemplateMapper.updateById(updateTemplate);
            }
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
        boolean expired = userCoupon.getExpireDate() != null && userCoupon.getExpireDate().isBefore(today);
        if (STATUS_USED.equals(userCoupon.getStatus())) {
            respVO.setStatusName("已使用");
        } else if (expired) {
            respVO.setStatusName("已过期");
            respVO.setStatus(3);
        } else {
            respVO.setStatusName("未使用");
        }
        respVO.setIsItExpired(expired || STATUS_USED.equals(userCoupon.getStatus()) ? 1 : 0);
        respVO.setWinAPrizeDate(userCoupon.getCreateTime());
        // 展示文案：去掉内部 lotteryRecordId 后缀
        String text = userCoupon.getDescription() != null ? userCoupon.getDescription() : userCoupon.getName();
        int sep = text != null ? text.indexOf("|lotteryRecordId=") : -1;
        if (sep >= 0) {
            text = text.substring(0, sep);
        }
        respVO.setText(text);
        if (userCoupon.getType() != null) {
            switch (userCoupon.getType()) {
                case 1 -> {
                    respVO.setTypeName("折扣卷");
                    respVO.setPrizeType("COUPON");
                    respVO.setDeduct(userCoupon.getValue() != null ? userCoupon.getValue() / 100.0 : 0.95);
                    respVO.setTips("无任何满减限制，下单任意金额可使用");
                }
                case 2 -> {
                    respVO.setTypeName("现金卷");
                    respVO.setPrizeType("CASH");
                    double yuan = userCoupon.getValue() != null ? userCoupon.getValue() / 100.0 : 12.0;
                    respVO.setDeduct(yuan);
                    respVO.setTips(String.format("付款时可抵扣%.0f元现金", yuan));
                }
                case 3 -> {
                    respVO.setTypeName("礼品卷");
                    respVO.setPrizeType("GIFT");
                    respVO.setDeduct(null);
                    respVO.setTips("随机送出饮品、水果、鸡腿、鸭腿等等其中一样");
                }
                default -> respVO.setTypeName("未知");
            }
        }
        if (userCoupon.getExpireDate() != null && !userCoupon.getExpireDate().isBefore(today)) {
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
