package cn.iocoder.yudao.module.takeout.dal.mysql.lottery;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.admin.lottery.vo.LotteryActivityPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.LotteryActivityDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 抽奖活动 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LotteryActivityMapper extends BaseMapperX<LotteryActivityDO> {

    default PageResult<LotteryActivityDO> selectPage(LotteryActivityPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<LotteryActivityDO>()
                .eqIfPresent(LotteryActivityDO::getMerchantId, reqVO.getMerchantId())
                .likeIfPresent(LotteryActivityDO::getTitle, reqVO.getTitle())
                .eqIfPresent(LotteryActivityDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(LotteryActivityDO::getStartTime, reqVO.getStartTime())
                .betweenIfPresent(LotteryActivityDO::getEndTime, reqVO.getEndTime())
                .betweenIfPresent(LotteryActivityDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(LotteryActivityDO::getId));
    }

    default List<LotteryActivityDO> selectActiveActivities(LocalDateTime now) {
        return selectList(new LambdaQueryWrapperX<LotteryActivityDO>()
                .eq(LotteryActivityDO::getStatus, 1) // 启用状态
                .le(LotteryActivityDO::getStartTime, now)
                .ge(LotteryActivityDO::getEndTime, now)
                .orderByDesc(LotteryActivityDO::getCreateTime));
    }

    default List<LotteryActivityDO> selectByMerchantId(Long merchantId) {
        return selectList(new LambdaQueryWrapperX<LotteryActivityDO>()
                .eq(LotteryActivityDO::getMerchantId, merchantId)
                .eq(LotteryActivityDO::getStatus, 1)
                .orderByDesc(LotteryActivityDO::getCreateTime));
    }

    default List<LotteryActivityDO> selectExpiredActivities(LocalDateTime now) {
        return selectList(new LambdaQueryWrapperX<LotteryActivityDO>()
                .eq(LotteryActivityDO::getStatus, 1) // 启用状态
                .lt(LotteryActivityDO::getEndTime, now) // 已过期
                .orderByDesc(LotteryActivityDO::getCreateTime));
    }

}