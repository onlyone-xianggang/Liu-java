package cn.iocoder.yudao.module.takeout.service.lottery;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.lottery.vo.LotteryRecordPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.LotteryRecordDO;

import java.util.List;

/**
 * 用户抽奖记录 Service 接口
 *
 * @author 芋道源码
 */
public interface LotteryRecordService {

    /** App 端强制：每日免费抽奖次数（普通用户） */
    int DAILY_FREE_CAP = 1;
    /** 测试账号每日免费抽奖次数 */
    int TEST_DAILY_FREE_CAP = 1000;
    /** App 端强制：每日广告获取抽奖机会上限 */
    int DAILY_AD_GRANT_CAP = 10;

    /**
     * 用户当日免费抽奖额度（普通 1，测试账号 10000）
     */
    int getDailyFreeCap(Long userId);

    /**
     * 用户当日剩余可抽次数（免费剩余 + 广告剩余），config / today-count / draw 必须共用
     */
    int getRemainingChances(Long userId, Long activityId);

    /**
     * 获得用户抽奖记录
     *
     * @param id 编号
     * @return 用户抽奖记录
     */
    LotteryRecordDO getLotteryRecord(Long id);

    /**
     * 获得用户抽奖记录分页
     *
     * @param pageReqVO 分页查询
     * @return 用户抽奖记录分页
     */
    PageResult<LotteryRecordDO> getLotteryRecordPage(LotteryRecordPageReqVO pageReqVO);

    /**
     * 获得用户在某个活动的抽奖记录
     *
     * @param userId 用户ID
     * @param activityId 活动ID
     * @return 抽奖记录列表
     */
    List<LotteryRecordDO> getLotteryRecordsByUserAndActivity(Long userId, Long activityId);

    /**
     * 获得用户的中奖记录
     *
     * @param userId 用户ID
     * @param activityId 活动ID（可为null，查询所有活动）
     * @return 中奖记录列表
     */
    List<LotteryRecordDO> getWinningRecords(Long userId, Long activityId);

    /**
     * 执行抽奖
     *
     * @param userId 用户ID
     * @param activityId 活动ID
     * @param lotteryType 抽奖类型（1免费/2广告奖励/3付费）
     * @return 抽奖记录
     */
    LotteryRecordDO doLottery(Long userId, Long activityId, Integer lotteryType);

    /**
     * 执行抽奖（付费抽奖需传 payOrderId）
     */
    LotteryRecordDO doLottery(Long userId, Long activityId, Integer lotteryType, Long payOrderId);

    /**
     * 创建付费抽奖支付单（已禁用）
     *
     * @return 支付单编号
     */
    Long createPaidLotteryPayOrder(Long userId, Long activityId);

    /**
     * 观看广告获取一次抽奖机会（每日上限 10 次）
     *
     * @return 今日广告已获得次数、剩余可获得次数、剩余可抽次数
     */
    java.util.Map<String, Integer> grantAdLotteryChance(Long userId, Long activityId);

    /**
     * 领取奖品
     *
     * @param recordId 抽奖记录ID
     * @param userId 用户ID
     */
    void claimPrize(Long recordId, Long userId);

    /**
     * 校验用户今日抽奖次数
     *
     * @param userId 用户ID
     * @param activityId 活动ID
     * @param lotteryType 抽奖类型
     * @return 是否可以抽奖
     */
    boolean canUserLottery(Long userId, Long activityId, Integer lotteryType);

    /**
     * 校验抽奖记录是否存在
     *
     * @param id 编号
     */
    void validateLotteryRecordExists(Long id);

    /**
     * 自动处理过期奖品
     *
     * @return 处理的记录数量
     */
    int processExpiredPrizes();

}