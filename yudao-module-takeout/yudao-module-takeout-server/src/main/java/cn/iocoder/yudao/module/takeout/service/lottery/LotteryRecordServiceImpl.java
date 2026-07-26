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
        // 付费抽奖：必须校验支付单
        if (type == 3) {
            validatePaidLotteryPayOrder(userId, activity, payOrderId);
        }

        // 2. 校验用户今日抽奖次数
        if (!canUserLottery(userId, activityId, type)) {
            throw exception(LOTTERY_COUNT_LIMIT);
        }

        // 3. 解析奖品配置并执行抽奖算法
        PrizeResult prizeResult = executeLotteryAlgorithm(activity.getPrizeConfig());

        // 4. 创建抽奖记录
        LotteryRecordDO lotteryRecord = LotteryRecordDO.builder()
                .userId(userId)
                .activityId(activityId)
                .lotteryType(type)
                .payOrderId(type == 3 ? payOrderId : null)
                .prizeType(prizeResult.getPrizeType())
                .prizeName(prizeResult.getPrizeName())
                .prizeValue(prizeResult.getPrizeValue())
                .prizeDetail(prizeResult.getPrizeDetail())
                .isWinning(prizeResult.isWinning() ? 1 : 0)
                .status(prizeResult.isWinning() ? 0 : 2) // 中奖：待领取，未中奖：已过期
                .build();
        lotteryRecordMapper.insert(lotteryRecord);

        // 5. 更新用户抽奖次数统计
        updateUserLotteryCount(userId, activityId, type);

        log.info("[doLottery] 用户 {} 在活动 {} 进行 {} 类型抽奖，结果：{}",
                userId, activityId, type, prizeResult.isWinning() ? "中奖" : "未中奖");

        return lotteryRecord;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPaidLotteryPayOrder(Long userId, Long activityId) {
        LotteryActivityDO activity = lotteryActivityService.getLotteryActivity(activityId);
        if (activity == null) {
            throw exception(LOTTERY_ACTIVITY_NOT_EXISTS);
        }
        if (!lotteryActivityService.isActivityValid(activity)) {
            throw exception(LOTTERY_ACTIVITY_NOT_ACTIVE);
        }
        Integer price = activity.getPaidLotteryPrice();
        if (price == null || price <= 0) {
            throw exception(LOTTERY_PAID_NOT_ENABLED);
        }
        if (!canUserLottery(userId, activityId, 3)) {
            throw exception(LOTTERY_COUNT_LIMIT);
        }
        String merchantOrderId = "lottery-" + activityId + "-" + userId + "-" + System.currentTimeMillis();
        return payOrderApi.createOrder(new PayOrderCreateReqDTO()
                .setAppKey(takeoutOrderProperties.getPayAppKey())
                .setUserIp(StrUtil.blankToDefault(getClientIP(), "127.0.0.1"))
                .setUserId(userId)
                .setUserType(UserTypeEnum.MEMBER.getValue())
                .setMerchantOrderId(merchantOrderId)
                .setSubject(StrUtil.maxLength("付费抽奖-" + activity.getTitle(), PayOrderCreateReqDTO.SUBJECT_MAX_LENGTH))
                .setBody("付费抽奖")
                .setPrice(price)
                .setExpireTime(addTime(takeoutOrderProperties.getPayExpireTime()))).getCheckedData();
    }

    private void validatePaidLotteryPayOrder(Long userId, LotteryActivityDO activity, Long payOrderId) {
        Integer price = activity.getPaidLotteryPrice();
        if (price == null || price <= 0) {
            throw exception(LOTTERY_PAID_NOT_ENABLED);
        }
        if (payOrderId == null) {
            throw exception(LOTTERY_PAID_ORDER_INVALID);
        }
        if (lotteryRecordMapper.selectByPayOrderId(payOrderId) != null) {
            throw exception(LOTTERY_PAID_ORDER_USED);
        }
        PayOrderRespDTO payOrder = payOrderApi.getOrder(payOrderId).getCheckedData();
        if (payOrder == null || !PayOrderStatusEnum.isSuccess(payOrder.getStatus())) {
            throw exception(LOTTERY_PAID_ORDER_INVALID);
        }
        if (payOrder.getPrice() == null || !payOrder.getPrice().equals(price)) {
            throw exception(LOTTERY_PAID_ORDER_INVALID);
        }
        String merchantOrderId = payOrder.getMerchantOrderId();
        String prefix = "lottery-" + activity.getId() + "-" + userId + "-";
        if (StrUtil.isBlank(merchantOrderId) || !merchantOrderId.startsWith(prefix)) {
            throw exception(LOTTERY_PAID_ORDER_INVALID);
        }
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

        if ("POINTS".equalsIgnoreCase(record.getPrizeType()) && record.getPrizeValue() != null && record.getPrizeValue() > 0) {
            takeoutPointsService.addPoints(userId, record.getPrizeValue(), "抽奖获得积分", null,
                    String.valueOf(recordId));
        } else if ("COUPON".equalsIgnoreCase(record.getPrizeType())) {
            Long templateId = resolveCouponTemplateId(record);
            if (templateId != null) {
                takeoutCouponService.receiveCoupon(userId, templateId);
            } else {
                log.warn("[claimPrize] COUPON 奖品缺少模板 ID，记录ID：{}", recordId);
            }
        }

        log.info("[claimPrize] 用户 {} 领取奖品，记录ID：{}", userId, recordId);
    }

    @Override
    public boolean canUserLottery(Long userId, Long activityId, Integer lotteryType) {
        LocalDate today = LocalDate.now();
        
        // 获取用户今日抽奖次数统计
        UserLotteryCountDO userCount = userLotteryCountMapper.selectByUserIdAndActivityIdAndDate(
                userId, activityId, today);
        
        // 获取活动配置
        LotteryActivityDO activity = lotteryActivityService.getLotteryActivity(activityId);
        if (activity == null) {
            return false;
        }

        // 根据抽奖类型判断是否还有次数
        switch (lotteryType) {
            case 1: // 免费抽奖
                int freeCount = userCount != null ? userCount.getFreeCount() : 0;
                return freeCount < activity.getDailyFreeCount();
            case 2: // 广告奖励
                int adCount = userCount != null ? userCount.getAdCount() : 0;
                Integer adRewardCount = activity.getAdRewardCount();
                return adRewardCount != null && adCount < adRewardCount;
            case 3: // 付费抽奖：必须已开启付费价，且受每日上限约束
                Integer paidPrice = activity.getPaidLotteryPrice();
                if (paidPrice == null || paidPrice <= 0) {
                    return false;
                }
                Integer dailyPaidLimit = activity.getDailyPaidCount();
                if (dailyPaidLimit == null || dailyPaidLimit <= 0) {
                    return true; // 0=不限制次数，仍需支付单
                }
                int paidCount = userCount != null && userCount.getPaidCount() != null ? userCount.getPaidCount() : 0;
                return paidCount < dailyPaidLimit;
            default:
                return false;
        }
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
     * 执行抽奖算法
     */
    private PrizeResult executeLotteryAlgorithm(List<cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO> prizeConfigList) {
        try {
            if (prizeConfigList == null || prizeConfigList.isEmpty()) {
                return createDefaultPrizeResult();
            }
            
            // 过滤启用的奖品
            List<cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO> enabledPrizes = prizeConfigList.stream()
                    .filter(prize -> prize.getStatus() != null && prize.getStatus() == 1)
                    .collect(java.util.stream.Collectors.toList());
                    
            if (enabledPrizes.isEmpty()) {
                return createDefaultPrizeResult();
            }
            
            // 生成随机数（0-1000，支持千分比概率）
            int randomNumber = cn.hutool.core.util.RandomUtil.randomInt(0, 1000);
            int currentRange = 0;
            
            // 遍历奖品配置，根据概率分布确定中奖结果
            for (cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO prize : enabledPrizes) {
                Integer probability = prize.getProbability();
                if (probability == null) {
                    continue;
                }
                
                if (randomNumber >= currentRange && randomNumber < currentRange + probability) {
                    // 中奖了，检查库存
                    Integer stock = prize.getStock();
                    if (stock != null && stock > 0 && stock <= 0) {
                        // 库存不足，继续下一个奖品
                        currentRange += probability;
                        continue;
                    }
                    
                    // 构造中奖结果
                    return PrizeResult.builder()
                            .winning(true)
                            .prizeType(prize.getPrizeType() != null ? prize.getPrizeType() : "COUPON")
                            .prizeName(prize.getPrizeName() != null ? prize.getPrizeName() : "奖品")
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

    /**
     * 创建默认未中奖结果
     */
    private PrizeResult createDefaultPrizeResult() {
        return PrizeResult.builder()
                .winning(false)
                .prizeType("NONE")
                .prizeName("谢谢参与")
                .prizeValue(0)
                .prizeDetail(new java.util.HashMap<>())
                .build();
    }

    /**
     * 创建奖品详情Map
     */
    private java.util.Map<String, Object> createPrizeDetailMap(cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO prize) {
        java.util.Map<String, Object> detailMap = new java.util.HashMap<>();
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
            // 创建新记录
            userCount = UserLotteryCountDO.builder()
                    .userId(userId)
                    .activityId(activityId)
                    .lotteryDate(today)
                    .freeCount(lotteryType == 1 ? 1 : 0)
                    .adCount(lotteryType == 2 ? 1 : 0)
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
                    updateObj.setFreeCount(userCount.getFreeCount() + 1);
                    break;
                case 2:
                    updateObj.setAdCount(userCount.getAdCount() + 1);
                    break;
                case 3:
                    updateObj.setPaidCount(userCount.getPaidCount() + 1);
                    break;
            }
            
            userLotteryCountMapper.updateById(updateObj);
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