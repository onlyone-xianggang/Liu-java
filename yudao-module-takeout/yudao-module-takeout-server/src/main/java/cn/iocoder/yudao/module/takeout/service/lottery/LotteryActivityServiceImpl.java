package cn.iocoder.yudao.module.takeout.service.lottery;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.lottery.vo.LotteryActivityPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.lottery.vo.LotteryActivitySaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.LotteryActivityDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO;
import cn.iocoder.yudao.module.takeout.dal.mysql.lottery.LotteryActivityMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.*;

/**
 * 抽奖活动 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class LotteryActivityServiceImpl implements LotteryActivityService {

    @Resource
    private LotteryActivityMapper lotteryActivityMapper;

    @Override
    public Long createLotteryActivity(@Valid LotteryActivitySaveReqVO createReqVO) {
        // 校验时间范围
        validateTimeRange(createReqVO.getStartTime(), createReqVO.getEndTime());
        
        // 插入
        LotteryActivityDO lotteryActivity = LotteryActivityDO.builder()
                .merchantId(createReqVO.getMerchantId())
                .title(createReqVO.getTitle())
                .description(createReqVO.getDescription())
                .startTime(createReqVO.getStartTime())
                .endTime(createReqVO.getEndTime())
                .prizeConfig(createReqVO.getPrizeConfig())
                .dailyFreeCount(createReqVO.getDailyFreeCount())
                .adRewardCount(createReqVO.getAdRewardCount())
                .paidLotteryPrice(createReqVO.getPaidLotteryPrice() != null ? createReqVO.getPaidLotteryPrice() : 0)
                .dailyPaidCount(createReqVO.getDailyPaidCount() != null ? createReqVO.getDailyPaidCount() : 0)
                .status(createReqVO.getStatus())
                .build();
        lotteryActivityMapper.insert(lotteryActivity);
        // 返回
        return lotteryActivity.getId();
    }

    @Override
    public void updateLotteryActivity(@Valid LotteryActivitySaveReqVO updateReqVO) {
        // 校验存在
        validateLotteryActivityExists(updateReqVO.getId());
        // 校验时间范围
        validateTimeRange(updateReqVO.getStartTime(), updateReqVO.getEndTime());

        // 更新
        LotteryActivityDO updateObj = LotteryActivityDO.builder()
                .id(updateReqVO.getId())
                .merchantId(updateReqVO.getMerchantId())
                .title(updateReqVO.getTitle())
                .description(updateReqVO.getDescription())
                .startTime(updateReqVO.getStartTime())
                .endTime(updateReqVO.getEndTime())
                .prizeConfig(updateReqVO.getPrizeConfig())
                .dailyFreeCount(updateReqVO.getDailyFreeCount())
                .adRewardCount(updateReqVO.getAdRewardCount())
                .paidLotteryPrice(updateReqVO.getPaidLotteryPrice() != null ? updateReqVO.getPaidLotteryPrice() : 0)
                .dailyPaidCount(updateReqVO.getDailyPaidCount() != null ? updateReqVO.getDailyPaidCount() : 0)
                .status(updateReqVO.getStatus())
                .build();
        lotteryActivityMapper.updateById(updateObj);
    }

    @Override
    public void deleteLotteryActivity(Long id) {
        // 校验存在
        validateLotteryActivityExists(id);
        // 删除
        lotteryActivityMapper.deleteById(id);
    }

    @Override
    public LotteryActivityDO getLotteryActivity(Long id) {
        return lotteryActivityMapper.selectById(id);
    }

    @Override
    public PageResult<LotteryActivityDO> getLotteryActivityPage(LotteryActivityPageReqVO pageReqVO) {
        return lotteryActivityMapper.selectPage(pageReqVO);
    }

    @Override
    public List<LotteryActivityDO> getActiveActivities() {
        LocalDateTime now = LocalDateTime.now();
        return lotteryActivityMapper.selectActiveActivities(now);
    }

    @Override
    public List<LotteryActivityDO> getActivitiesByMerchantId(Long merchantId) {
        return lotteryActivityMapper.selectByMerchantId(merchantId);
    }

    @Override
    public void validateLotteryActivityExists(Long id) {
        if (lotteryActivityMapper.selectById(id) == null) {
            throw exception(LOTTERY_ACTIVITY_NOT_EXISTS);
        }
    }

    @Override
    public boolean isActivityValid(LotteryActivityDO activity) {
        if (activity == null || !activity.getStatus().equals(1)) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        return !now.isBefore(activity.getStartTime()) && !now.isAfter(activity.getEndTime());
    }

    @Override
    public int updateExpiredActivities() {
        LocalDateTime now = LocalDateTime.now();
        List<LotteryActivityDO> expiredActivities = lotteryActivityMapper.selectExpiredActivities(now);
        
        int updateCount = 0;
        for (LotteryActivityDO activity : expiredActivities) {
            LotteryActivityDO updateObj = LotteryActivityDO.builder()
                    .id(activity.getId())
                    .status(2) // 设置为过期状态
                    .build();
            lotteryActivityMapper.updateById(updateObj);
            updateCount++;
        }
        
        return updateCount;
    }

    /**
     * 校验时间范围
     */
    private void validateTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime.isAfter(endTime)) {
            throw exception(LOTTERY_ACTIVITY_TIME_INVALID);
        }
    }

    /**
     * 将JSON字符串转换为PrizeConfigDTO列表
     */
    private java.util.List<PrizeConfigDTO> parsePrizeConfigString(String prizeConfigStr) {
        if (prizeConfigStr == null || prizeConfigStr.trim().isEmpty()) {
            return new java.util.ArrayList<>();
        }
        
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(prizeConfigStr, new TypeReference<java.util.List<PrizeConfigDTO>>() {});
        } catch (Exception e) {
            // 解析失败，返回默认配置
            return java.util.List.of(
                PrizeConfigDTO.builder()
                    .prizeType("NONE")
                    .prizeName("谢谢参与")
                    .prizeValue(0)
                    .probability(1000) // 100%
                    .stock(-1)
                    .status(1)
                    .build()
            );
        }
    }

}