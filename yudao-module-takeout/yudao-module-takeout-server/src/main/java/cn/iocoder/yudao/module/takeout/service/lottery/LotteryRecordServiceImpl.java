package cn.iocoder.yudao.module.takeout.service.lottery;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.lottery.vo.LotteryRecordPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.LotteryActivityDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.LotteryRecordDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.UserLotteryCountDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.lottery.LotteryRecordMapper;
import cn.iocoder.yudao.module.takeout.dal.mysql.lottery.UserLotteryCountMapper;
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
        // 1. 校验活动是否存在且有效
        LotteryActivityDO activity = lotteryActivityService.getLotteryActivity(activityId);
        if (activity == null) {
            throw exception(LOTTERY_ACTIVITY_NOT_EXISTS);
        }
        if (!lotteryActivityService.isActivityValid(activity)) {
            throw exception(LOTTERY_ACTIVITY_NOT_ACTIVE);
        }

        // 2. 校验用户今日抽奖次数
        if (!canUserLottery(userId, activityId, lotteryType)) {
            throw exception(LOTTERY_COUNT_LIMIT);
        }

        // 3. 解析奖品配置并执行抽奖算法
        PrizeResult prizeResult = executeLotteryAlgorithm(activity.getPrizeConfig());

        // 4. 创建抽奖记录
        LotteryRecordDO lotteryRecord = LotteryRecordDO.builder()
                .userId(userId)
                .activityId(activityId)
                .lotteryType(lotteryType)
                .prizeType(prizeResult.getPrizeType())
                .prizeName(prizeResult.getPrizeName())
                .prizeValue(prizeResult.getPrizeValue())
                .prizeDetail(prizeResult.getPrizeDetail())
                .isWinning(prizeResult.isWinning() ? 1 : 0)
                .status(prizeResult.isWinning() ? 0 : 2) // 中奖：待领取，未中奖：已过期
                .build();
        lotteryRecordMapper.insert(lotteryRecord);

        // 5. 更新用户抽奖次数统计
        updateUserLotteryCount(userId, activityId, lotteryType);

        log.info("[doLottery] 用户 {} 在活动 {} 进行 {} 类型抽奖，结果：{}", 
                userId, activityId, lotteryType, prizeResult.isWinning() ? "中奖" : "未中奖");

        return lotteryRecord;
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

        // TODO: 这里可以加入实际的奖品发放逻辑，比如发放优惠券、积分等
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
            case 3: // 付费抽奖
                // 付费抽奖通常不限制次数，这里可以根据业务需求调整
                return true;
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
    private PrizeResult executeLotteryAlgorithm(String prizeConfigJson) {
        try {
            JSONArray prizeArray = JSONUtil.parseArray(prizeConfigJson);
            
            // 生成随机数（0-100000，支持5位小数的概率）
            int randomNumber = RandomUtil.randomInt(0, 100000);
            int currentRange = 0;
            
            // 遍历奖品配置，根据概率分布确定中奖结果
            for (int i = 0; i < prizeArray.size(); i++) {
                JSONObject prize = prizeArray.getJSONObject(i);
                BigDecimal probability = prize.getBigDecimal("probability");
                int range = probability.multiply(new BigDecimal("100000")).intValue();
                
                if (randomNumber >= currentRange && randomNumber < currentRange + range) {
                    // 中奖了，检查库存
                    Integer remainingCount = prize.getInt("remainingCount");
                    if (remainingCount != null && remainingCount <= 0) {
                        // 库存不足，继续下一个奖品
                        currentRange += range;
                        continue;
                    }
                    
                    // 构造中奖结果
                    return PrizeResult.builder()
                            .winning(true)
                            .prizeType(prize.getStr("type", "coupon"))
                            .prizeName(prize.getStr("name"))
                            .prizeValue(prize.getInt("value", 0))
                            .prizeDetail(prize.toString())
                            .build();
                }
                
                currentRange += range;
            }
            
            // 未中奖
            return PrizeResult.builder()
                    .winning(false)
                    .prizeType("none")
                    .prizeName("谢谢参与")
                    .prizeValue(0)
                    .prizeDetail("{}")
                    .build();
                    
        } catch (Exception e) {
            log.error("[executeLotteryAlgorithm] 抽奖算法执行异常", e);
            // 异常情况返回未中奖
            return PrizeResult.builder()
                    .winning(false)
                    .prizeType("none")
                    .prizeName("谢谢参与")
                    .prizeValue(0)
                    .prizeDetail("{}")
                    .build();
        }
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
        private String prizeDetail;
    }

}