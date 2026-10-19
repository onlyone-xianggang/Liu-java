package cn.iocoder.yudao.module.takeout.service.lottery;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.pay.api.order.PayOrderApi;
import cn.iocoder.yudao.module.pay.api.order.dto.PayOrderCreateReqDTO;
import cn.iocoder.yudao.module.pay.api.order.dto.PayOrderRespDTO;
import cn.iocoder.yudao.module.pay.enums.order.PayOrderStatusEnum;
import cn.iocoder.yudao.module.takeout.controller.admin.lottery.vo.LotteryRecordPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.LotteryActivityDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.LotteryRecordDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.UserLotteryCountDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.lottery.LotteryRecordMapper;
import cn.iocoder.yudao.module.takeout.dal.mysql.lottery.UserLotteryCountMapper;
import cn.iocoder.yudao.module.takeout.framework.order.config.TakeoutOrderProperties;
import cn.iocoder.yudao.module.takeout.service.points.TakeoutPointsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.date.LocalDateTimeUtils.addTime;
import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getClientIP;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.*;

/**
 * 用户抽奖记录 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class LotteryRecordServiceImpl implements LotteryRecordService {

    @Resource
    private LotteryRecordMapper lotteryRecordMapper;
    
    @Resource
    private UserLotteryCountMapper userLotteryCountMapper;
    
    @Resource
    private LotteryActivityService lotteryActivityService;

    @Resource
    private TakeoutPointsService takeoutPointsService;

    @Resource
    private cn.iocoder.yudao.module.takeout.service.coupon.TakeoutCouponService takeoutCouponService;

    @Resource
    private PayOrderApi payOrderApi;

    @Resource
    private TakeoutOrderProperties takeoutOrderProperties;

    @Resource
    private cn.iocoder.yudao.module.takeout.dal.mysql.order.OrderMapper orderMapper;

    @Resource
    private cn.iocoder.yudao.module.member.api.user.MemberUserApi memberUserApi;

    /**
     * 测试用手机号：每日免费额度 {@link #TEST_DAILY_FREE_CAP}（按手机号匹配，避免 userId 漂移）
     */
    private static final java.util.Set<String> TEST_LOTTERY_MOBILES = java.util.Set.of(
            "17341574887",
            "18166253250",
            "18166253520",
            "15601691388"
    );

    @Override
    public int getDailyFreeCap(Long userId) {
        if (userId != null && isTestLotteryUser(userId)) {
            return TEST_DAILY_FREE_CAP;
        }
        return DAILY_FREE_CAP;
    }

    private boolean isTestLotteryUser(Long userId) {
        try {
            var user = memberUserApi.getUser(userId).getCheckedData();
            if (user != null && user.getMobile() != null
                    && TEST_LOTTERY_MOBILES.contains(user.getMobile().trim())) {
                return true;
            }
        } catch (Exception e) {
            log.warn("[isTestLotteryUser] 查询用户手机号失败 userId={}", userId, e);
        }
        return false;
    }

    @Override
    public int getRemainingChances(Long userId, Long activityId) {
        // 与 totalChances / today-count 同源：仅免费额度剩余（广告次数单独走 watch-ad）
        if (userId == null || activityId == null) {
            return getDailyFreeCap(userId);
        }
        LocalDate today = LocalDate.now();
        UserLotteryCountDO userCount = userLotteryCountMapper.selectByUserIdAndActivityIdAndDate(
                userId, activityId, today);
        int freeUsed = userCount != null && userCount.getFreeCount() != null ? userCount.getFreeCount() : 0;
        return Math.max(0, getDailyFreeCap(userId) - freeUsed);
    }

    @Override
    public LotteryRecordDO getLotteryRecord(Long id) {
        return lotteryRecordMapper.selectById(id);
    }

    @Override
    public PageResult<LotteryRecordDO> getLotteryRecordPage(LotteryRecordPageReqVO pageReqVO) {
        return lotteryRecordMapper.selectPage(pageReqVO);
    }

    @Override
    public List<LotteryRecordDO> getLotteryRecordsByUserAndActivity(Long userId, Long activityId) {
        return lotteryRecordMapper.selectByUserIdAndActivityId(userId, activityId);
    }

    @Override
    public List<LotteryRecordDO> getWinningRecords(Long userId, Long activityId) {
        return lotteryRecordMapper.selectWinningRecords(userId, activityId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LotteryRecordDO doLottery(Long userId, Long activityId, Integer lotteryType) {
        return doLottery(userId, activityId, lotteryType, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LotteryRecordDO doLottery(Long userId, Long activityId, Integer lotteryType, Long payOrderId) {
        // 1. 校验活动是否存在且有效
        LotteryActivityDO activity = lotteryActivityService.getLotteryActivity(activityId);
        if (activity == null) {
            throw exception(LOTTERY_ACTIVITY_NOT_EXISTS);
        }
        if (!lotteryActivityService.isActivityValid(activity)) {
            throw exception(LOTTERY_ACTIVITY_NOT_ACTIVE);
        }

        Integer type = lotteryType != null ? lotteryType : 1;
        if (type == 3) {
            throw exception(LOTTERY_PAID_DISABLED);
        }
        // 付费抽奖已禁用；保留分支仅为兼容旧入参
        if (type == 3) {
            validatePaidLotteryPayOrder(userId, activity, payOrderId);
        }

        // 2. 校验用户今日抽奖次数
        if (!canUserLottery(userId, activityId, type)) {
            throw exception(LOTTERY_COUNT_LIMIT);
        }

        // 3. 解析奖品配置并执行抽奖算法（内置转盘 + 现金券动态配额）
        PrizeResult prizeResult = executeLotteryAlgorithm(userId, activity);

        // 4. 创建抽奖记录
        boolean winning = prizeResult.isWinning();
        boolean again = "AGAIN".equalsIgnoreCase(prizeResult.getPrizeType());
        LotteryRecordDO lotteryRecord = LotteryRecordDO.builder()
                .userId(userId)
                .activityId(activityId)
                .lotteryType(type)
                .payOrderId(type == 3 ? payOrderId : null)
                .prizeType(prizeResult.getPrizeType())
                .prizeName(prizeResult.getPrizeName())
                .prizeValue(prizeResult.getPrizeValue())
                .prizeDetail(prizeResult.getPrizeDetail())
                .isWinning(winning ? 1 : 0)
                // 再来一次 / 谢谢参与：无需领取；其他中奖待领取
                .status(winning && !again ? 0 : 2)
                .build();
        lotteryRecordMapper.insert(lotteryRecord);

        // 5. 更新用户抽奖次数统计
        updateUserLotteryCount(userId, activityId, type);
        // 再来一次：回补一次同类型抽奖机会
        if (again) {
            grantAgainChance(userId, activityId, type);
        }

        log.info("[doLottery] 用户 {} 在活动 {} 进行 {} 类型抽奖，结果：{}",
                userId, activityId, type, prizeResult.isWinning() ? "中奖" : "未中奖");

        return lotteryRecord;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPaidLotteryPayOrder(Long userId, Long activityId) {
        // 合规：禁止付费抽奖
        throw exception(LOTTERY_PAID_DISABLED);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Integer> grantAdLotteryChance(Long userId, Long activityId) {
        LotteryActivityDO activity = lotteryActivityService.getLotteryActivity(activityId);
        if (activity == null) {
            throw exception(LOTTERY_ACTIVITY_NOT_EXISTS);
        }
        if (!lotteryActivityService.isActivityValid(activity)) {
            throw exception(LOTTERY_ACTIVITY_NOT_ACTIVE);
        }
        LocalDate today = LocalDate.now();
        UserLotteryCountDO userCount = userLotteryCountMapper.selectByUserIdAndActivityIdAndDate(
                userId, activityId, today);
        int granted = userCount != null && userCount.getAdCount() != null ? userCount.getAdCount() : 0;
        if (granted >= DAILY_AD_GRANT_CAP) {
            throw exception(LOTTERY_AD_CHANCE_LIMIT);
        }
        if (userCount == null) {
            userCount = UserLotteryCountDO.builder()
                    .userId(userId)
                    .activityId(activityId)
                    .lotteryDate(today)
                    .freeCount(0)
                    .adCount(1)
                    .paidCount(0)
                    .build();
            userLotteryCountMapper.insert(userCount);
            granted = 1;
        } else {
            granted = granted + 1;
            UserLotteryCountDO updateObj = UserLotteryCountDO.builder()
                    .id(userCount.getId())
                    .adCount(granted)
                    .build();
            userLotteryCountMapper.updateById(updateObj);
        }
        int usedAd = countTodayDrawsByType(userId, activityId, 2);
        Map<String, Integer> result = new java.util.HashMap<>();
        result.put("adGranted", granted);
        result.put("adRemainingGrant", DAILY_AD_GRANT_CAP - granted);
        result.put("adRemainingDraw", Math.max(0, granted - usedAd));
        result.put("adDailyLimit", DAILY_AD_GRANT_CAP);
        // 与 config / today-count 对齐的总剩余次数
        result.put("remainingChances", getRemainingChances(userId, activityId));
        result.put("chances", getRemainingChances(userId, activityId));
        return result;
    }

    private void validatePaidLotteryPayOrder(Long userId, LotteryActivityDO activity, Long payOrderId) {
        throw exception(LOTTERY_PAID_DISABLED);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void claimPrize(Long recordId, Long userId) {
        // 校验抽奖记录
        LotteryRecordDO record = lotteryRecordMapper.selectById(recordId);
        if (record == null) {
            throw exception(LOTTERY_RECORD_NOT_EXISTS);
        }
        if (!record.getUserId().equals(userId)) {
            throw exception(LOTTERY_RECORD_NOT_EXISTS);
        }
        if (!record.getIsWinning().equals(1)) {
            throw exception(LOTTERY_RECORD_NOT_EXISTS);
        }
        if (!record.getStatus().equals(0)) {
            throw exception(LOTTERY_RECORD_NOT_EXISTS);
        }

        // 更新记录状态
        LotteryRecordDO updateObj = LotteryRecordDO.builder()
                .id(recordId)
                .status(1) // 已领取
                .claimedTime(LocalDateTime.now())
                .build();
        lotteryRecordMapper.updateById(updateObj);

        String prizeType = record.getPrizeType();
        if ("POINTS".equalsIgnoreCase(prizeType) && record.getPrizeValue() != null && record.getPrizeValue() > 0) {
            // 抽奖积分直接入会员积分账户，永久有效
            takeoutPointsService.addPoints(userId, record.getPrizeValue(), "抽奖获得积分", null,
                    String.valueOf(recordId));
        } else if ("CASH".equalsIgnoreCase(prizeType)
                || "COUPON".equalsIgnoreCase(prizeType)
                || "GIFT".equalsIgnoreCase(prizeType)) {
            // 与转盘奖项绑定：中奖即发卡，无需后台建模板/发券/领券
            Long couponId = takeoutCouponService.grantLotteryPrizeCard(
                    userId, prizeType, record.getPrizeName(), record.getPrizeValue(), recordId);
            if (couponId == null) {
                log.warn("[claimPrize] 发卡失败 type={} recordId={}", prizeType, recordId);
            }
        }

        log.info("[claimPrize] 用户 {} 领取奖品，记录ID：{}", userId, recordId);
    }

    @Override
    public boolean canUserLottery(Long userId, Long activityId, Integer lotteryType) {
        LocalDate today = LocalDate.now();
        UserLotteryCountDO userCount = userLotteryCountMapper.selectByUserIdAndActivityIdAndDate(
                userId, activityId, today);
        LotteryActivityDO activity = lotteryActivityService.getLotteryActivity(activityId);
        if (activity == null) {
            return false;
        }

        switch (lotteryType) {
            case 1: // 免费：普通每日 1 次；测试账号每日 10000 次
                int freeCount = userCount != null && userCount.getFreeCount() != null ? userCount.getFreeCount() : 0;
                return freeCount < getDailyFreeCap(userId);
            case 2: // 广告：需先看广告获得次数；adCount=今日已获得；已用=当日 type=2 抽奖次数
                int granted = userCount != null && userCount.getAdCount() != null ? userCount.getAdCount() : 0;
                if (granted <= 0) {
                    return false;
                }
                int usedAd = countTodayDrawsByType(userId, activityId, 2);
                return usedAd < granted && granted <= DAILY_AD_GRANT_CAP;
            case 3: // 付费抽奖已禁用
                return false;
            default:
                return false;
        }
    }

    private int countTodayDrawsByType(Long userId, Long activityId, Integer lotteryType) {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDate.now().atTime(LocalTime.MAX);
        Long cnt = lotteryRecordMapper.countTodayLotteriesByType(userId, activityId, lotteryType, start, end);
        return cnt != null ? cnt.intValue() : 0;
    }

    @Override
    public void validateLotteryRecordExists(Long id) {
        if (lotteryRecordMapper.selectById(id) == null) {
            throw exception(LOTTERY_RECORD_NOT_EXISTS);
        }
    }

    @Override
    public int processExpiredPrizes() {
        // 处理7天前的未领取奖品，设置为过期
        LocalDateTime expireTime = LocalDateTime.now().minusDays(7);
        List<LotteryRecordDO> expiredRecords = lotteryRecordMapper.selectExpiredRecords(expireTime);
        
        int processedCount = 0;
        for (LotteryRecordDO record : expiredRecords) {
            LotteryRecordDO updateObj = LotteryRecordDO.builder()
                    .id(record.getId())
                    .status(2) // 已过期
                    .build();
            lotteryRecordMapper.updateById(updateObj);
            processedCount++;
        }
        
        return processedCount;
    }

    /**
     * 执行抽奖算法（内置奖项顺序 + 现金券动态配额）
     */
    private PrizeResult executeLotteryAlgorithm(Long userId, LotteryActivityDO activity) {
        try {
            List<cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO> prizeConfigList =
                    resolvePrizeConfigs(activity);
            List<cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO> enabledPrizes =
                    applyCashCouponQuota(userId, activity.getId(),
                            LotteryBuiltinPrizes.drawablePrizes(prizeConfigList));
            if (enabledPrizes.isEmpty()) {
                return createDefaultPrizeResult();
            }

            int total = enabledPrizes.stream()
                    .mapToInt(p -> p.getProbability() != null ? p.getProbability() : 0)
                    .sum();
            if (total <= 0) {
                return createDefaultPrizeResult();
            }
            int randomNumber = cn.hutool.core.util.RandomUtil.randomInt(0, total);
            int currentRange = 0;
            for (cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO prize : enabledPrizes) {
                Integer probability = prize.getProbability();
                if (probability == null || probability <= 0) {
                    continue;
                }
                if (randomNumber >= currentRange && randomNumber < currentRange + probability) {
                    boolean winning = !"NONE".equalsIgnoreCase(prize.getPrizeType());
                    return PrizeResult.builder()
                            .winning(winning)
                            .prizeType(prize.getPrizeType() != null ? prize.getPrizeType() : "NONE")
                            .prizeName(prize.getPrizeName() != null ? prize.getPrizeName() : "谢谢参与")
                            .prizeValue(prize.getPrizeValue() != null ? prize.getPrizeValue() : 0)
                            .prizeDetail(createPrizeDetailMap(prize))
                            .build();
                }
                currentRange += probability;
            }
            return createDefaultPrizeResult();
        } catch (Exception e) {
            log.error("[executeLotteryAlgorithm] 抽奖算法执行异常", e);
            return createDefaultPrizeResult();
        }
    }

    private List<cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO> resolvePrizeConfigs(
            LotteryActivityDO activity) {
        List<cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO> builtin =
                LotteryBuiltinPrizes.defaultPrizeConfigs();
        if (activity == null || activity.getPrizeConfig() == null || activity.getPrizeConfig().isEmpty()) {
            return builtin;
        }
        // 活动配置若含 prizeId，则覆盖对应内置项的概率/模板；展示顺序仍用内置
        java.util.Map<Integer, cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO> byId =
                new java.util.HashMap<>();
        for (cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO p : activity.getPrizeConfig()) {
            if (p != null && p.getPrizeId() != null) {
                byId.put(p.getPrizeId(), p);
            }
        }
        if (byId.isEmpty()) {
            return builtin;
        }
        List<cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO> merged = new java.util.ArrayList<>();
        for (cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO base : builtin) {
            cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO override = byId.get(base.getPrizeId());
            if (override == null) {
                merged.add(base);
                continue;
            }
            merged.add(cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO.builder()
                    .prizeId(base.getPrizeId())
                    .prizeName(override.getPrizeName() != null ? override.getPrizeName() : base.getPrizeName())
                    .prizeType(override.getPrizeType() != null ? override.getPrizeType() : base.getPrizeType())
                    .prizeValue(override.getPrizeValue() != null ? override.getPrizeValue() : base.getPrizeValue())
                    .probability(override.getProbability() != null ? override.getProbability() : base.getProbability())
                    .stock(override.getStock() != null ? override.getStock() : base.getStock())
                    .prizeIcon(override.getPrizeIcon() != null ? override.getPrizeIcon() : base.getPrizeIcon())
                    .description(override.getDescription() != null ? override.getDescription() : base.getDescription())
                    .couponTemplateId(override.getCouponTemplateId() != null
                            ? override.getCouponTemplateId() : base.getCouponTemplateId())
                    .status(override.getStatus() != null ? override.getStatus() : base.getStatus())
                    .build());
        }
        return merged;
    }

    /**
     * 12 元现金券：日配额 = 1 + 昨日订单/50；达上限或用户当日已中则概率并入「1积分」。
     */
    private List<cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO> applyCashCouponQuota(
            Long userId, Long activityId,
            List<cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO> prizes) {
        LocalDate today = LocalDate.now();
        Long yesterdayOrders = orderMapper.selectCountPaidOnDate(today.minusDays(1));
        int quota = LotteryBuiltinPrizes.CASH_BASE_QUOTA
                + (yesterdayOrders != null ? yesterdayOrders.intValue() : 0) / LotteryBuiltinPrizes.CASH_ORDERS_PER_EXTRA;
        String cashName = "12元现金卷";
        Long todayWins = lotteryRecordMapper.countPrizeWinsOnDate(activityId, cashName, today);
        Long userWins = lotteryRecordMapper.countUserPrizeWinsOnDate(userId, activityId, cashName, today);
        boolean cashDisabled = (todayWins != null && todayWins >= quota)
                || (userWins != null && userWins > 0);

        List<cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO> adjusted = new java.util.ArrayList<>();
        int moved = 0;
        cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO pointPrize = null;
        for (cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO p : prizes) {
            if (p.getPrizeId() != null && p.getPrizeId() == LotteryBuiltinPrizes.PRIZE_CASH_12 && cashDisabled) {
                moved = p.getProbability() != null ? p.getProbability() : 0;
                continue;
            }
            if (p.getPrizeId() != null && p.getPrizeId() == LotteryBuiltinPrizes.PRIZE_POINT_1) {
                pointPrize = p;
                continue;
            }
            adjusted.add(p);
        }
        if (pointPrize != null) {
            int base = pointPrize.getProbability() != null ? pointPrize.getProbability() : 0;
            adjusted.add(cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO.builder()
                    .prizeId(pointPrize.getPrizeId())
                    .prizeName(pointPrize.getPrizeName())
                    .prizeType(pointPrize.getPrizeType())
                    .prizeValue(pointPrize.getPrizeValue())
                    .probability(base + moved)
                    .stock(pointPrize.getStock())
                    .prizeIcon(pointPrize.getPrizeIcon())
                    .description(pointPrize.getDescription())
                    .couponTemplateId(pointPrize.getCouponTemplateId())
                    .status(pointPrize.getStatus())
                    .build());
        } else if (moved > 0) {
            adjusted.add(cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO.builder()
                    .prizeId(LotteryBuiltinPrizes.PRIZE_POINT_1)
                    .prizeName("1积分")
                    .prizeType("POINTS")
                    .prizeValue(1)
                    .probability(moved)
                    .stock(-1)
                    .status(1)
                    .build());
        }
        return adjusted;
    }

    private void grantAgainChance(Long userId, Long activityId, Integer lotteryType) {
        LocalDate today = LocalDate.now();
        UserLotteryCountDO userCount = userLotteryCountMapper.selectByUserIdAndActivityIdAndDate(
                userId, activityId, today);
        if (userCount == null) {
            return;
        }
        if (lotteryType != null && lotteryType == 2) {
            int ad = userCount.getAdCount() != null ? userCount.getAdCount() : 0;
            userLotteryCountMapper.updateById(UserLotteryCountDO.builder()
                    .id(userCount.getId())
                    .adCount(ad + 1)
                    .build());
        } else {
            int free = userCount.getFreeCount() != null ? userCount.getFreeCount() : 0;
            userLotteryCountMapper.updateById(UserLotteryCountDO.builder()
                    .id(userCount.getId())
                    .freeCount(Math.max(0, free - 1))
                    .build());
        }
    }

    /**
     * 创建默认未中奖结果
     */
    private PrizeResult createDefaultPrizeResult() {
        java.util.Map<String, Object> detail = new java.util.HashMap<>();
        detail.put("prizeId", LotteryBuiltinPrizes.PRIZE_THANKS);
        return PrizeResult.builder()
                .winning(false)
                .prizeType("NONE")
                .prizeName("谢谢参与")
                .prizeValue(0)
                .prizeDetail(detail)
                .build();
    }

    /**
     * 创建奖品详情Map
     */
    private java.util.Map<String, Object> createPrizeDetailMap(cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO prize) {
        java.util.Map<String, Object> detailMap = new java.util.HashMap<>();
        if (prize.getPrizeId() != null) {
            detailMap.put("prizeId", prize.getPrizeId());
        }
        detailMap.put("prizeType", prize.getPrizeType());
        detailMap.put("prizeName", prize.getPrizeName());
        detailMap.put("prizeValue", prize.getPrizeValue());
        detailMap.put("description", prize.getDescription());
        detailMap.put("prizeIcon", prize.getPrizeIcon());
        if (prize.getCouponTemplateId() != null) {
            detailMap.put("couponTemplateId", prize.getCouponTemplateId());
        }
        return detailMap;
    }

    private Long resolveCouponTemplateId(LotteryRecordDO record) {
        Map<String, Object> detail = record.getPrizeDetail();
        if (detail != null && detail.get("couponTemplateId") != null) {
            return Long.valueOf(String.valueOf(detail.get("couponTemplateId")));
        }
        if (record.getPrizeValue() != null && record.getPrizeValue() > 0 && record.getPrizeValue() <= 100) {
            return record.getPrizeValue().longValue();
        }
        return null;
    }

    /**
     * 更新用户抽奖次数统计
     */
    private void updateUserLotteryCount(Long userId, Long activityId, Integer lotteryType) {
        LocalDate today = LocalDate.now();
        
        UserLotteryCountDO userCount = userLotteryCountMapper.selectByUserIdAndActivityIdAndDate(
                userId, activityId, today);
        
        if (userCount == null) {
            // 创建新记录；type=2 不应走到这里（应先 watch-ad），兜底不写 adCount
            userCount = UserLotteryCountDO.builder()
                    .userId(userId)
                    .activityId(activityId)
                    .lotteryDate(today)
                    .freeCount(lotteryType == 1 ? 1 : 0)
                    .adCount(0)
                    .paidCount(lotteryType == 3 ? 1 : 0)
                    .build();
            userLotteryCountMapper.insert(userCount);
        } else {
            // 更新现有记录
            UserLotteryCountDO updateObj = UserLotteryCountDO.builder()
                    .id(userCount.getId())
                    .build();
            
            switch (lotteryType) {
                case 1:
                    updateObj.setFreeCount((userCount.getFreeCount() != null ? userCount.getFreeCount() : 0) + 1);
                    break;
                case 2:
                    // adCount 表示「看广告已获得次数」，抽奖消耗不增加 adCount
                    break;
                case 3:
                    updateObj.setPaidCount((userCount.getPaidCount() != null ? userCount.getPaidCount() : 0) + 1);
                    break;
            }
            if (lotteryType != 2) {
                userLotteryCountMapper.updateById(updateObj);
            }
        }
    }

    /**
     * 抽奖结果内部类
     */
    @lombok.Data
    @lombok.Builder
    private static class PrizeResult {
        private boolean winning;
        private String prizeType;
        private String prizeName;
        private Integer prizeValue;
        private java.util.Map<String, Object> prizeDetail;
    }

}