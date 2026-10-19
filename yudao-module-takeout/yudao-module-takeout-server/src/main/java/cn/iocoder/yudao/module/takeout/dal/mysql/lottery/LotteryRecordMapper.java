package cn.iocoder.yudao.module.takeout.dal.mysql.lottery;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.admin.lottery.vo.LotteryRecordPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.LotteryRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户抽奖记录 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LotteryRecordMapper extends BaseMapperX<LotteryRecordDO> {

    default PageResult<LotteryRecordDO> selectPage(LotteryRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<LotteryRecordDO>()
                .eqIfPresent(LotteryRecordDO::getUserId, reqVO.getUserId())
                .eqIfPresent(LotteryRecordDO::getActivityId, reqVO.getActivityId())
                .eqIfPresent(LotteryRecordDO::getLotteryType, reqVO.getLotteryType())
                .eqIfPresent(LotteryRecordDO::getIsWinning, reqVO.getIsWinning())
                .eqIfPresent(LotteryRecordDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(LotteryRecordDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(LotteryRecordDO::getCreateTime));
    }

    default List<LotteryRecordDO> selectByUserIdAndActivityId(Long userId, Long activityId) {
        return selectList(new LambdaQueryWrapperX<LotteryRecordDO>()
                .eq(LotteryRecordDO::getUserId, userId)
                .eq(LotteryRecordDO::getActivityId, activityId)
                .orderByDesc(LotteryRecordDO::getCreateTime));
    }

    default List<LotteryRecordDO> selectWinningRecords(Long userId, Long activityId) {
        return selectList(new LambdaQueryWrapperX<LotteryRecordDO>()
                .eq(LotteryRecordDO::getUserId, userId)
                .eqIfPresent(LotteryRecordDO::getActivityId, activityId)
                .eq(LotteryRecordDO::getIsWinning, 1) // 中奖记录
                .eq(LotteryRecordDO::getStatus, 0) // 待领取
                .orderByDesc(LotteryRecordDO::getCreateTime));
    }

    default List<LotteryRecordDO> selectExpiredRecords(LocalDateTime expireTime) {
        return selectList(new LambdaQueryWrapperX<LotteryRecordDO>()
                .eq(LotteryRecordDO::getIsWinning, 1) // 中奖记录
                .eq(LotteryRecordDO::getStatus, 0) // 待领取
                .lt(LotteryRecordDO::getCreateTime, expireTime) // 超过有效期
                .orderByDesc(LotteryRecordDO::getCreateTime));
    }

    default Long countTodayLotteries(Long userId, Long activityId, LocalDateTime startOfDay, LocalDateTime endOfDay) {
        return selectCount(new LambdaQueryWrapperX<LotteryRecordDO>()
                .eq(LotteryRecordDO::getUserId, userId)
                .eq(LotteryRecordDO::getActivityId, activityId)
                .between(LotteryRecordDO::getCreateTime, startOfDay, endOfDay));
    }

    default Long countTodayLotteriesByType(Long userId, Long activityId, Integer lotteryType,
                                           LocalDateTime startOfDay, LocalDateTime endOfDay) {
        return selectCount(new LambdaQueryWrapperX<LotteryRecordDO>()
                .eq(LotteryRecordDO::getUserId, userId)
                .eq(LotteryRecordDO::getActivityId, activityId)
                .eq(LotteryRecordDO::getLotteryType, lotteryType)
                .between(LotteryRecordDO::getCreateTime, startOfDay, endOfDay));
    }

    default List<LotteryRecordDO> selectRecentWinners(int limit) {
        return selectList(new LambdaQueryWrapperX<LotteryRecordDO>()
                .eq(LotteryRecordDO::getIsWinning, 1)
                .orderByDesc(LotteryRecordDO::getCreateTime)
                .last("LIMIT " + limit));
    }

    default LotteryRecordDO selectByPayOrderId(Long payOrderId) {
        if (payOrderId == null) {
            return null;
        }
        return selectOne(LotteryRecordDO::getPayOrderId, payOrderId);
    }

    /** 统计某日某奖品中奖次数（按奖品名，兼容历史数据） */
    default Long countPrizeWinsOnDate(Long activityId, String prizeName, LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        return selectCount(new LambdaQueryWrapperX<LotteryRecordDO>()
                .eq(LotteryRecordDO::getActivityId, activityId)
                .eq(LotteryRecordDO::getIsWinning, 1)
                .eq(LotteryRecordDO::getPrizeName, prizeName)
                .ge(LotteryRecordDO::getCreateTime, start)
                .lt(LotteryRecordDO::getCreateTime, end));
    }

    default Long countUserPrizeWinsOnDate(Long userId, Long activityId, String prizeName, LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        return selectCount(new LambdaQueryWrapperX<LotteryRecordDO>()
                .eq(LotteryRecordDO::getUserId, userId)
                .eq(LotteryRecordDO::getActivityId, activityId)
                .eq(LotteryRecordDO::getIsWinning, 1)
                .eq(LotteryRecordDO::getPrizeName, prizeName)
                .ge(LotteryRecordDO::getCreateTime, start)
                .lt(LotteryRecordDO::getCreateTime, end));
    }

}