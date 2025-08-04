package cn.iocoder.yudao.module.takeout.service.lottery;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.lottery.vo.LotteryActivityPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.lottery.vo.LotteryActivitySaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.LotteryActivityDO;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 抽奖活动 Service 接口
 *
 * @author 芋道源码
 */
public interface LotteryActivityService {

    /**
     * 创建抽奖活动
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createLotteryActivity(@Valid LotteryActivitySaveReqVO createReqVO);

    /**
     * 更新抽奖活动
     *
     * @param updateReqVO 更新信息
     */
    void updateLotteryActivity(@Valid LotteryActivitySaveReqVO updateReqVO);

    /**
     * 删除抽奖活动
     *
     * @param id 编号
     */
    void deleteLotteryActivity(Long id);

    /**
     * 获得抽奖活动
     *
     * @param id 编号
     * @return 抽奖活动
     */
    LotteryActivityDO getLotteryActivity(Long id);

    /**
     * 获得抽奖活动分页
     *
     * @param pageReqVO 分页查询
     * @return 抽奖活动分页
     */
    PageResult<LotteryActivityDO> getLotteryActivityPage(LotteryActivityPageReqVO pageReqVO);

    /**
     * 获得当前生效的抽奖活动列表
     *
     * @return 活动列表
     */
    List<LotteryActivityDO> getActiveActivities();

    /**
     * 获得商家的抽奖活动列表
     *
     * @param merchantId 商家ID
     * @return 活动列表
     */
    List<LotteryActivityDO> getActivitiesByMerchantId(Long merchantId);

    /**
     * 校验抽奖活动是否存在
     *
     * @param id 编号
     */
    void validateLotteryActivityExists(Long id);

    /**
     * 校验抽奖活动是否有效（时间范围内且启用状态）
     *
     * @param activity 抽奖活动
     * @return 是否有效
     */
    boolean isActivityValid(LotteryActivityDO activity);

    /**
     * 自动更新过期活动状态
     *
     * @return 更新的活动数量
     */
    int updateExpiredActivities();

}