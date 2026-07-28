package cn.iocoder.yudao.module.takeout.controller.app.lottery;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.app.lottery.vo.AppLotteryDrawReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.lottery.vo.AppLotteryResultRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.lottery.vo.AppLotteryRulesRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.lottery.vo.AppLotteryPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.lottery.vo.AppWinnerRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.lottery.vo.AppLotteryConfigRespVO;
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
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import cn.iocoder.yudao.module.takeout.dal.mysql.lottery.LotteryRecordMapper;
import cn.iocoder.yudao.module.takeout.dal.mysql.lottery.UserLotteryCountMapper;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.UserLotteryCountDO;
import cn.iocoder.yudao.module.takeout.controller.admin.lottery.vo.LotteryRecordPageReqVO;
import cn.iocoder.yudao.framework.common.exception.ServiceException;

import java.time.LocalDate;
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

    @Resource
    private LotteryRecordMapper lotteryRecordMapper;

    @Resource
    private UserLotteryCountMapper userLotteryCountMapper;

    @GetMapping("/config")
    @Operation(summary = "获得抽奖配置")
    @PermitAll
    public CommonResult<AppLotteryConfigRespVO> getLotteryConfig() {
        Long userId = getLoginUserId();

        try {
            // 获取当前有效的活动
            LotteryActivityDO activity = getActiveActivity();
            if (activity == null) {
                return success(createDefaultLotteryConfig());
            }

            // 未登录用户可浏览活动与奖项，剩余次数按未使用展示
            int todayFreeUsed = userId != null ? getTodayFreeUsed(userId, activity.getId()) : 0;
            int remainingChances = Math.max(0, LotteryRecordService.DAILY_FREE_CAP - todayFreeUsed);
            
            // 构建奖项列表
            List<AppLotteryConfigRespVO.LotteryAward> awards = activity.getPrizeConfig().stream()
                    .map(this::buildLotteryAward)
                    .toList();
            
            // 构建规则列表
            List<AppLotteryConfigRespVO.LotteryRule> rules = buildLotteryRules();
            
            AppLotteryConfigRespVO config = AppLotteryConfigRespVO.builder()
                    .activityId(activity.getId())
                    .activityName(activity.getTitle())
                    .awards(awards)
                    .rules(rules)
                    .remainingChances(remainingChances)
                    .totalChances(LotteryRecordService.DAILY_FREE_CAP)
                    .paidLotteryPrice(0)
                    .nextFreeTime(userId != null ? calculateNextFreeTime(userId, activity) : null)
                    .status(activity.getStatus())
                    .build();
            
            return success(config);
            
        } catch (Exception e) {
            log.error("获取抽奖配置失败，用户ID: {}", userId, e);
            return success(createDefaultLotteryConfig());
        }
    }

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

            int lotteryType = resolveLotteryType(drawReqVO);
            
            // 检查用户是否有抽奖资格（付费另校验支付单）
            if (!lotteryRecordService.canUserLottery(userId, activity.getId(), lotteryType)) {
                return success(createNoEligibilityResult());
            }
            
            // 执行抽奖
            LotteryRecordDO record = lotteryRecordService.doLottery(
                    userId, activity.getId(), lotteryType, drawReqVO.getPayOrderId());

            // 中奖后自动发放奖品
            boolean winning = record.getIsWinning() != null && record.getIsWinning() == 1
                    && !"NONE".equalsIgnoreCase(record.getPrizeType());
            if (winning) {
                lotteryRecordService.claimPrize(record.getId(), userId);
            }

            int remainingChances = Math.max(0,
                    LotteryRecordService.DAILY_FREE_CAP - getTodayFreeUsed(userId, activity.getId()));

            // 构建返回结果
            AppLotteryResultRespVO result = new AppLotteryResultRespVO();
            result.setSuccess(true);
            result.setActivityId(activity.getId());
            result.setActivityName(activity.getTitle());
            result.setRecordId(record.getId());
            result.setWinning(winning);
            result.setPrizeType(winning ? 1 : 0);
            result.setPrizeTypeCode(record.getPrizeType());
            result.setPrizeName(record.getPrizeName());
            result.setPrizeValue(record.getPrizeValue());
            result.setRemainingChances(remainingChances);
            result.setMessage(winning ? "恭喜中奖！" : "谢谢参与");
            result.setDrawTime(LocalDateTime.now());
            
            log.info("用户 {} 参与抽奖，活动ID: {}, 奖品: {}", userId, activity.getId(), record.getPrizeName());
            return success(result);
            
        } catch (ServiceException e) {
            return success(createErrorResult(e.getMessage()));
        } catch (Exception e) {
            log.error("抽奖失败，用户ID: {}", userId, e);
            return success(createErrorResult("抽奖失败，请稍后重试"));
        }
    }

    @PostMapping("/create-pay-order")
    @Operation(summary = "创建付费抽奖支付单（已禁用）")
    @Parameter(name = "activityId", description = "活动ID", required = true)
    @Deprecated
    public CommonResult<Long> createPaidLotteryPayOrder(@RequestParam("activityId") Long activityId) {
        return success(lotteryRecordService.createPaidLotteryPayOrder(getLoginUserId(), activityId));
    }

    @PostMapping("/watch-ad-chance")
    @Operation(summary = "观看广告获取抽奖机会（每日上限10次）")
    @Parameter(name = "activityId", description = "活动ID，可空则取当前活动", example = "1")
    public CommonResult<java.util.Map<String, Integer>> watchAdForChance(
            @RequestParam(value = "activityId", required = false) Long activityId) {
        Long userId = getLoginUserId();
        LotteryActivityDO activity = activityId != null
                ? lotteryActivityService.getLotteryActivity(activityId)
                : getActiveActivity();
        if (activity == null) {
            return success(createNoActivityAdResult());
        }
        return success(lotteryRecordService.grantAdLotteryChance(userId, activity.getId()));
    }

    @GetMapping("/rules")
    @Operation(summary = "获得抽奖规则")
    @PermitAll
    public CommonResult<AppLotteryRulesRespVO> getLotteryRules() {
        try {
            LotteryActivityDO activity = getActiveActivity();
            if (activity == null) {
                return success(createDefaultRules());
            }
            
            AppLotteryRulesRespVO rules = new AppLotteryRulesRespVO();
            rules.setActivityName(activity.getTitle());
            rules.setRulesText(activity.getDescription());
            rules.setDailyFreeCount(LotteryRecordService.DAILY_FREE_CAP);
            rules.setAdRewardCount(LotteryRecordService.DAILY_AD_GRANT_CAP);
            
            return success(rules);
            
        } catch (Exception e) {
            log.error("获取抽奖规则失败", e);
            return success(createDefaultRules());
        }
    }

    @GetMapping("/winners")
    @Operation(summary = "获得中奖名单")
    @Parameter(name = "limit", description = "获取数量", example = "10")
    @PermitAll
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
    @Operation(summary = "获得今日剩余免费抽奖次数")
    public CommonResult<Integer> getTodayLotteryCount() {
        Long userId = getLoginUserId();
        
        try {
            LotteryActivityDO activity = getActiveActivity();
            if (activity == null) {
                return success(0);
            }
            int todayFreeUsed = getTodayFreeUsed(userId, activity.getId());
            int remainingCount = Math.max(0, LotteryRecordService.DAILY_FREE_CAP - todayFreeUsed);
            return success(remainingCount);
            
        } catch (Exception e) {
            log.error("获取今日抽奖次数失败，用户ID: {}", userId, e);
            return success(0);
        }
    }

    // =========================== 私有方法 ===========================

    /**
     * 获取当前有效的活动
     */
    private LotteryActivityDO getActiveActivity() {
        List<LotteryActivityDO> activities = lotteryActivityService.getActiveActivities();
        return activities.isEmpty() ? null : activities.get(0);
    }

    /**
     * 检查用户抽奖资格
     */
    private boolean checkUserEligibility(Long userId, Long activityId) {
        return lotteryRecordService.canUserLottery(userId, activityId, 1);
    }

    private int resolveLotteryType(AppLotteryDrawReqVO drawReqVO) {
        if (Boolean.TRUE.equals(drawReqVO.getUseAdReward())) {
            return 2;
        }
        if (drawReqVO.getDrawType() != null) {
            return drawReqVO.getDrawType();
        }
        return 1;
    }

    /**
     * 获取最近中奖记录
     */
    private List<LotteryRecordDO> getRecentWinners(Long limit) {
        return lotteryRecordMapper.selectRecentWinners(limit.intValue());
    }

    /**
     * 获取用户抽奖记录
     */
    private PageResult<LotteryRecordDO> getUserRecords(Long userId, Integer pageNo, Integer pageSize) {
        LotteryRecordPageReqVO reqVO = new LotteryRecordPageReqVO();
        reqVO.setUserId(userId);
        reqVO.setPageNo(pageNo);
        reqVO.setPageSize(pageSize);
        return lotteryRecordService.getLotteryRecordPage(reqVO);
    }

    /**
     * 获取今日免费抽奖已用次数
     */
    private int getTodayDrawCount(Long userId, Long activityId) {
        UserLotteryCountDO userCount = userLotteryCountMapper.selectByUserIdAndActivityIdAndDate(
                userId, activityId, LocalDate.now());
        return userCount != null ? userCount.getFreeCount() : 0;
    }

    private int getTodayDrawCount(Long userId) {
        LotteryActivityDO activity = getActiveActivity();
        if (activity == null) {
            return 0;
        }
        return getTodayDrawCount(userId, activity.getId());
    }

    /**
     * 构建抽奖奖项
     */
    private AppLotteryConfigRespVO.LotteryAward buildLotteryAward(PrizeConfigDTO prizeConfig) {
        return AppLotteryConfigRespVO.LotteryAward.builder()
                .id(prizeConfig.hashCode()) // 使用hashCode作为ID
                .label(prizeConfig.getPrizeName())
                .type(prizeConfig.getPrizeType())
                .value(prizeConfig.getPrizeValue())
                .probability(prizeConfig.getProbability())
                .stock(prizeConfig.getStock())
                .icon(prizeConfig.getPrizeIcon())
                .build();
    }

    /**
     * 构建抽奖规则列表
     */
    private List<AppLotteryConfigRespVO.LotteryRule> buildLotteryRules() {
        List<AppLotteryConfigRespVO.LotteryRule> rules = new ArrayList<>();
        rules.add(AppLotteryConfigRespVO.LotteryRule.builder()
                .id(1)
                .text("1. 每日登录可获得 1 次免费抽奖机会；用完后可观看广告再获得机会，每日最多 10 次;")
                .build());
        rules.add(AppLotteryConfigRespVO.LotteryRule.builder()
                .id(2)
                .text("2. 奖品（优惠券等）仅通过抽奖发放，发放至个人卡券包，下单时可选用;")
                .build());
        rules.add(AppLotteryConfigRespVO.LotteryRule.builder()
                .id(3)
                .text("3. 卡券有效期以券面规则为准，过期自动作废;")
                .build());
        rules.add(AppLotteryConfigRespVO.LotteryRule.builder()
                .id(4)
                .text("4. 不支持付费购买抽奖次数；最终解释权归主办方所有;")
                .build());
        return rules;
    }

    /**
     * 计算下次免费时间
     */
    private LocalDateTime calculateNextFreeTime(Long userId, LotteryActivityDO activity) {
        int todayCount = getTodayFreeUsed(userId, activity != null ? activity.getId() : null);
        if (todayCount >= LotteryRecordService.DAILY_FREE_CAP) {
            return LocalDateTime.now().plusDays(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        }
        return null;
    }

    private int getTodayFreeUsed(Long userId, Long activityId) {
        if (userId == null || activityId == null) {
            return 0;
        }
        UserLotteryCountDO userCount = userLotteryCountMapper.selectByUserIdAndActivityIdAndDate(
                userId, activityId, LocalDate.now());
        return userCount != null && userCount.getFreeCount() != null ? userCount.getFreeCount() : 0;
    }

    private java.util.Map<String, Integer> createNoActivityAdResult() {
        java.util.Map<String, Integer> result = new java.util.HashMap<>();
        result.put("adGranted", 0);
        result.put("adRemainingGrant", 0);
        result.put("adRemainingDraw", 0);
        result.put("adDailyLimit", LotteryRecordService.DAILY_AD_GRANT_CAP);
        return result;
    }

    /**
     * 创建默认抽奖配置
     */
    private AppLotteryConfigRespVO createDefaultLotteryConfig() {
        List<AppLotteryConfigRespVO.LotteryAward> awards = new ArrayList<>();
        awards.add(AppLotteryConfigRespVO.LotteryAward.builder()
                .id(1)
                .label("12元现金券")
                .type("COUPON")
                .value(1200)
                .probability(100)
                .stock(100)
                .icon("http://example.com/coupon.png")
                .build());
        awards.add(AppLotteryConfigRespVO.LotteryAward.builder()
                .id(5)
                .label("谢谢参与")
                .type("NONE")
                .value(0)
                .probability(700)
                .stock(-1)
                .icon("http://example.com/thanks.png")
                .build());

        return AppLotteryConfigRespVO.builder()
                .activityId(1L)
                .activityName("幸运大转盘")
                .awards(awards)
                .rules(buildLotteryRules())
                .remainingChances(1)
                .totalChances(LotteryRecordService.DAILY_FREE_CAP)
                .paidLotteryPrice(0)
                .nextFreeTime(null)
                .status(1)
                .build();
    }

    /**
     * 构建中奖者响应VO
     */
    private AppWinnerRespVO buildWinnerRespVO(LotteryRecordDO record) {
        AppWinnerRespVO winner = new AppWinnerRespVO();
        winner.setId(record.getId());
        winner.setUserNickname(maskUserNickname(record.getUserId()));
        winner.setPrizeName(record.getPrizeName());
        winner.setPrizeType(Integer.valueOf(record.getPrizeType()));
        winner.setWinTime(record.getCreateTime());
        
        // 设置前端期望字段
        winner.setName(maskUserNickname(record.getUserId()));
        winner.setImg(List.of("http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/6e6abae0e89c7088bed1db20dfd30f713fd3fdf74bb8df3247fa46c2a29afd0c.jpg"));
        winner.setWinningName(record.getPrizeName());
        winner.setWinningTime(record.getCreateTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        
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