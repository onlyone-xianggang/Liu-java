package cn.iocoder.yudao.module.takeout.service.coupon;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.app.coupon.vo.*;
import cn.iocoder.yudao.module.takeout.dal.dataobject.coupon.UserCouponDO;

import java.util.List;
import java.util.Map;

public interface TakeoutCouponService {

    PageResult<AppCouponTemplateRespVO> getTemplatePage(AppCouponTemplatePageReqVO pageReqVO);

    boolean receiveCoupon(Long userId, Long templateId);

    /**
     * 抽奖中奖直接发卡（不依赖优惠券模板）：
     * CASH→满减 type2 / 24h；COUPON→折扣 type1 / 72h；GIFT→礼品 type3 / 72h
     *
     * @return 用户券 ID，非卡券奖项返回 null
     */
    Long grantLotteryPrizeCard(Long userId, String prizeType, String prizeName, Integer prizeValue, Long lotteryRecordId);

    PageResult<AppUserCouponRespVO> getMyCouponPage(Long userId, AppUserCouponPageReqVO pageReqVO);

    /** 现有卡券：未使用且未过期 */
    PageResult<AppUserCouponRespVO> getMyValidCoupons(Long userId, AppUserCouponPageReqVO pageReqVO);

    /**
     * 已使用/已过期卡券：过期或使用后仍展示 30 天（720 小时）
     */
    PageResult<AppUserCouponRespVO> getMyInvalidCoupons(Long userId, AppUserCouponPageReqVO pageReqVO);

    List<AppUserCouponRespVO> getAvailableCoupons(Long userId, Long merchantId, Integer amount);

    Map<String, Long> getMyCouponCount(Long userId);

    AppCouponCheckRespVO checkCouponUsable(Long userId, Long couponId, Long merchantId, Integer amount);

    int calcDiscountAmount(UserCouponDO coupon, int orderAmount);

    UserCouponDO validateAndGetUsableCoupon(Long userId, Long couponId, Long merchantId, int orderAmount);

    void markCouponUsed(Long userId, Long couponId, Long orderId);

    /**
     * 订单取消时恢复优惠券（仅当券因该订单被标记已使用时）
     */
    void restoreCouponOnCancel(Long userId, Long orderId, Long couponId);

}
