package cn.iocoder.yudao.module.takeout.controller.app.lottery;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.app.lottery.vo.AppLotteryDrawReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.lottery.vo.AppLotteryResultRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.lottery.vo.AppLotteryRulesRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.lottery.vo.AppLotteryPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.lottery.vo.AppWinnerRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.LotteryActivityDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.LotteryRecordDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO;
import cn.iocoder.yudao.module.takeout.service.lottery.LotteryActivityService;
import cn.iocoder.yudao.module.takeout.service.lottery.LotteryRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 外卖抽奖")
@RestController
@RequestMapping("/takeout/lottery")
@Validated
@Slf4j
public class AppTakeoutLotteryController {

    @Resource
    private LotteryActivityService lotteryActivityService;

    @Resource
    private LotteryRecordService lotteryRecordService;

    @PostMapping("/draw")
    @Operation(summary = "参与抽奖")
    public CommonResult<AppLotteryResultRespVO> drawLottery(@Valid @RequestBody AppLotteryDrawReqVO drawReqVO) {
        Long userId = getLoginUserId();
        
        try {
            // 获取当前有效的抽奖活动
            LotteryActivityDO activity = getActiveActivity();
            if (activity == null) {
                return success(createNoActivityResult());
            }
            
            // 检查用户是否有抽奖资格
            if (!checkUserEligibility(userId, activity.getId())) {
                return success(createNoEligibilityResult());
            }
            
            // 执行抽奖逻辑
            LotteryRecordDO record = createTempLotteryRecord(activity.getId(), userId);
            
            // 构建返回结果
            AppLotteryResultRespVO result = new AppLotteryResultRespVO();
            result.setSuccess(true);
            result.setActivityId(activity.getId());
            result.setActivityName(activity.getTitle());
            result.setPrizeType(Integer.valueOf(record.getPrizeType()));
            result.setPrizeName(record.getPrizeName());
            result.setPrizeValue(record.getPrizeValue());
            result.setDrawTime(LocalDateTime.now());
            
            log.info("用户 {} 参与抽奖，活动ID: {}, 奖品: {}", userId, activity.getId(), record.getPrizeName());
            return success(result);
            
        } catch (Exception e) {
            log.error("抽奖失败，用户ID: {}", userId, e);
            return success(createErrorResult("抽奖失败，请稍后重试"));
        }
    }

    @GetMapping("/rules")
    @Operation(summary = "获得抽奖规则")
    public CommonResult<AppLotteryRulesRespVO> getLotteryRules() {
        try {
            LotteryActivityDO activity = getActiveActivity();
            if (activity == null) {
                return success(createDefaultRules());
            }
            
            AppLotteryRulesRespVO rules = new AppLotteryRulesRespVO();
            rules.setActivityName(activity.getTitle());
            rules.setRulesText(activity.getDescription());
            rules.setDailyFreeCount(activity.getDailyFreeCount());
            
            return success(rules);
            
        } catch (Exception e) {
            log.error("获取抽奖规则失败", e);
            return success(createDefaultRules());
        }
    }

    @GetMapping("/winners")
    @Operation(summary = "获得中奖名单")
    @Parameter(name = "limit", description = "获取数量", example = "10")
    public CommonResult<List<AppWinnerRespVO>> getWinners(@RequestParam(value = "limit", defaultValue = "10") Integer limit) {
        try {
            List<LotteryRecordDO> recentWinners = getRecentWinners(limit.longValue());
            List<AppWinnerRespVO> result = recentWinners.stream()
                    .map(this::buildWinnerRespVO)
                    .toList();
            
            return success(result);
            
        } catch (Exception e) {
            log.error("获取中奖名单失败", e);
            return success(new ArrayList<>());
        }
    }

    @GetMapping("/my/records")
    @Operation(summary = "获得我的抽奖记录")
    public CommonResult<PageResult<AppLotteryResultRespVO>> getMyLotteryRecords(@Valid AppLotteryPageReqVO pageReqVO) {
        Long userId = getLoginUserId();
        
        try {
            PageResult<LotteryRecordDO> pageResult = getUserRecords(userId, pageReqVO.getPageNo(), pageReqVO.getPageSize());
            
            List<AppLotteryResultRespVO> result = pageResult.getList().stream()
                    .map(this::buildLotteryResultRespVO)
                    .toList();
            
            return success(new PageResult<>(result, pageResult.getTotal()));
            
        } catch (Exception e) {
            log.error("获取抽奖记录失败，用户ID: {}", userId, e);
            return success(new PageResult<>(new ArrayList<>(), 0L));
        }
    }

    @GetMapping("/today-count")
    @Operation(summary = "获得今日免费抽奖次数")
    public CommonResult<Integer> getTodayLotteryCount() {
        Long userId = getLoginUserId();
        
        try {
            int todayCount = getTodayDrawCount(userId);
            
            // 返回剩余免费次数
            int remainingCount = Math.max(0, 3 - todayCount); // 假设每天3次免费机会
            
            return success(remainingCount);
            
        } catch (Exception e) {
            log.error("获取今日抽奖次数失败，用户ID: {}", userId, e);
            return success(3); // 返回默认值
        }
    }

    // =========================== 私有方法 ===========================

    /**
     * 获取当前有效的活动（临时实现）
     */
    private LotteryActivityDO getActiveActivity() {
        return LotteryActivityDO.builder()
                .id(1L)
                .title("每日免费抽奖")
                .description("每日免费抽奖活动，赢取精美奖品！规则：1.每天可免费抽奖3次 2.奖品包括优惠券、积分等 3.中奖后请及时使用")
                .prizeConfig(List.of(
                        PrizeConfigDTO.builder()
                                .prizeType("COUPON")
                                .prizeName("优惠券")
                                .prizeValue(500) // 5元优惠券
                                .probability(100) // 10%概率
                                .stock(100)
                                .prizeIcon("http://example.com/coupon.png")
                                .description("5元优惠券")
                                .status(1)
                                .build(),
                        PrizeConfigDTO.builder()
                                .prizeType("POINTS")
                                .prizeName("积分")
                                .prizeValue(100) // 100积分
                                .probability(200) // 20%概率
                                .stock(200)
                                .prizeIcon("http://example.com/points.png")
                                .description("100积分奖励")
                                .status(1)
                                .build(),
                        PrizeConfigDTO.builder()
                                .prizeType("NONE")
                                .prizeName("谢谢参与")
                                .prizeValue(0)
                                .probability(700) // 70%概率
                                .stock(-1) // 无限
                                .prizeIcon("http://example.com/thanks.png")
                                .description("谢谢参与，下次再来")
                                .status(1)
                                .build()
                ))
                .dailyFreeCount(3)
                .status(1)
                .build();
    }

    /**
     * 检查用户抽奖资格
     */
    private boolean checkUserEligibility(Long userId, Long activityId) {
        int todayCount = getTodayDrawCount(userId);
        return todayCount < 3; // 每天最多3次
    }

    /**
     * 创建临时抽奖记录
     */
    private LotteryRecordDO createTempLotteryRecord(Long activityId, Long userId) {
        return LotteryRecordDO.builder()
                .id(System.currentTimeMillis())
                .userId(userId)
                .activityId(activityId)
                .lotteryType(1) // 免费抽奖
                .prizeType("1")
                .prizeName("谢谢参与")
                .prizeValue(0)
                .isWinning(0) // 未中奖
                .status(1)
                .build();
    }

    /**
     * 获取最近中奖记录（临时实现）
     */
    private List<LotteryRecordDO> getRecentWinners(Long limit) {
        return new ArrayList<>(); // 返回空列表
    }

    /**
     * 获取用户抽奖记录（临时实现）
     */
    private PageResult<LotteryRecordDO> getUserRecords(Long userId, Integer pageNo, Integer pageSize) {
        return new PageResult<>(new ArrayList<>(), 0L);
    }

    /**
     * 获取今日抽奖次数（临时实现）
     */
    private int getTodayDrawCount(Long userId) {
        return 0; // 临时返回0
    }

    /**
     * 构建中奖者响应VO
     */
    private AppWinnerRespVO buildWinnerRespVO(LotteryRecordDO record) {
        AppWinnerRespVO winner = new AppWinnerRespVO();
        winner.setUserNickname(maskUserNickname(record.getUserId()));
        winner.setPrizeName(record.getPrizeName());
        winner.setWinTime(record.getCreateTime());
        return winner;
    }

    /**
     * 构建抽奖结果响应VO
     */
    private AppLotteryResultRespVO buildLotteryResultRespVO(LotteryRecordDO record) {
        AppLotteryResultRespVO result = new AppLotteryResultRespVO();
        result.setSuccess(record.getIsWinning() == 1);
        result.setPrizeType(Integer.valueOf(record.getPrizeType()));
        result.setPrizeName(record.getPrizeName());
        result.setPrizeValue(record.getPrizeValue());
        result.setDrawTime(record.getCreateTime());
        return result;
    }

    /**
     * 用户昵称脱敏
     */
    private String maskUserNickname(Long userId) {
        String userIdStr = userId.toString();
        if (userIdStr.length() <= 3) {
            return "用户***";
        }
        return "用户" + userIdStr.substring(0, 2) + "***";
    }

    /**
     * 创建无活动结果
     */
    private AppLotteryResultRespVO createNoActivityResult() {
        AppLotteryResultRespVO result = new AppLotteryResultRespVO();
        result.setSuccess(false);
        result.setMessage("当前没有进行中的抽奖活动");
        return result;
    }

    /**
     * 创建无资格结果
     */
    private AppLotteryResultRespVO createNoEligibilityResult() {
        AppLotteryResultRespVO result = new AppLotteryResultRespVO();
        result.setSuccess(false);
        result.setMessage("今日抽奖次数已用完，明天再来吧！");
        return result;
    }

    /**
     * 创建错误结果
     */
    private AppLotteryResultRespVO createErrorResult(String message) {
        AppLotteryResultRespVO result = new AppLotteryResultRespVO();
        result.setSuccess(false);
        result.setMessage(message);
        return result;
    }

    /**
     * 创建默认抽奖规则
     */
    private AppLotteryRulesRespVO createDefaultRules() {
        AppLotteryRulesRespVO rules = new AppLotteryRulesRespVO();
        rules.setActivityName("每日免费抽奖");
        rules.setRulesText("每日免费抽奖活动，赢取精美奖品！");
        rules.setDailyFreeCount(3);
        return rules;
    }
}