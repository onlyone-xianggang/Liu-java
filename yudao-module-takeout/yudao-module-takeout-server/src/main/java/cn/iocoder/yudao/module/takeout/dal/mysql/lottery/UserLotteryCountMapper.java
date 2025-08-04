package cn.iocoder.yudao.module.takeout.dal.mysql.lottery;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.UserLotteryCountDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;

/**
 * 用户每日抽奖次数统计 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface UserLotteryCountMapper extends BaseMapperX<UserLotteryCountDO> {

    default UserLotteryCountDO selectByUserIdAndActivityIdAndDate(Long userId, Long activityId, LocalDate lotteryDate) {
        return selectOne(new LambdaQueryWrapperX<UserLotteryCountDO>()
                .eq(UserLotteryCountDO::getUserId, userId)
                .eq(UserLotteryCountDO::getActivityId, activityId)
                .eq(UserLotteryCountDO::getLotteryDate, lotteryDate));
    }

}