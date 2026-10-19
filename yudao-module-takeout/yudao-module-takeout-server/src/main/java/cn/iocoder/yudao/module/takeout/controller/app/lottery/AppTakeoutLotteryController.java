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
import cn.iocoder.yudao.module.takeout.service.lottery.LotteryBuiltinPrizes;
import cn.iocoder.yudao.module.takeout.service.lottery.LotteryRecordService;
import cn.iocoder.yudao.module.takeout.service.coupon.TakeoutCouponService;
import cn.iocoder.yudao.module.takeout.service.points.TakeoutPointsService;
import cn.iocoder.yudao.module.takeout.controller.app.coupon.vo.AppUserCouponPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.coupon.vo.AppUserCouponRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.points.vo.AppPointsSummaryRespVO;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.hutool.core.util.StrUtil;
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
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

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

    @Resource
    private TakeoutCouponService takeoutCouponService;

    @Resource
    private TakeoutPointsService takeoutPointsService;

    @Resource
    private MemberUserApi memberUserApi;

    /** 无会员头像时的占位图 */
    private static final String DEFAULT_WINNER_AVATAR =
            "http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/6e6abae0e89c7088bed1db20dfd30f713fd3fdf74bb8df3247fa46c2a29afd0c.jpg";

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

            // 未登录：展示普通额度 1；已登录：与 today-count 共用同一计算
            int remainingChances = lotteryRecordService.getRemainingChances(userId, activity.getId());
            int totalChances = lotteryRecordService.getDailyFreeCap(userId);

            List<PrizeConfigDTO> prizeConfigs = resolveDisplayPrizes(activity);
            List<AppLotteryConfigRespVO.LotteryAward> awards = prizeConfigs.stream()
                    .map(this::buildLotteryAward)
                    .toList();
            List<AppLotteryConfigRespVO.LotteryRule> rules = LotteryBuiltinPrizes.defaultRules();

            AppLotteryConfigRespVO config = AppLotteryConfigRespVO.builder()
                    .activityId(activity.getId())
                    .activityName(activity.getTitle())
                    .awards(awards)
                    .rules(rules)
                    .remainingChances(remainingChances)
                    .totalChances(totalChances)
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

            // drawType=2 / useAdReward 表示想用广告次数；若广告次数不够但免费仍有余，自动改走免费
            int lotteryType = resolveLotteryType(drawReqVO, userId, activity.getId());
            
            // 检查用户是否有抽奖资格（付费另校验支付单）
            if (!lotteryRecordService.canUserLottery(userId, activity.getId(), lotteryType)) {
                AppLotteryResultRespVO denied = createNoEligibilityResult();
                denied.setActivityId(activity.getId());
                denied.setActivityName(activity.getTitle());
                denied.setRemainingChances(lotteryRecordService.getRemainingChances(userId, activity.getId()));
                return success(denied);
            }
            
            // 执行抽奖
            LotteryRecordDO record = lotteryRecordService.doLottery(
                    userId, activity.getId(), lotteryType, drawReqVO.getPayOrderId());

            // 中奖后自动发放奖品（再来一次已在抽奖流程回补次数，无需领取）
            String prizeType = record.getPrizeType();
            boolean winning = record.getIsWinning() != null && record.getIsWinning() == 1
                    && !"NONE".equalsIgnoreCase(prizeType)
                    && !"AGAIN".equalsIgnoreCase(prizeType)
                    && !"START".equalsIgnoreCase(prizeType);
            if (winning) {
                lotteryRecordService.claimPrize(record.getId(), userId);
            }

            int remainingChances = lotteryRecordService.getRemainingChances(userId, activity.getId());

            // 构建返回结果（prizeId = 转盘格子 id，供前端停轮）
            AppLotteryResultRespVO result = new AppLotteryResultRespVO();
            result.setSuccess(true);
            result.setActivityId(activity.getId());
            result.setActivityName(activity.getTitle());
            result.setRecordId(record.getId());
            result.setPrizeId(resolvePrizeId(record));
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
            
            Long userId = null;
            try {
                userId = getLoginUserId();
            } catch (Exception ignored) {
                // PermitAll：未登录按普通额度
            }
            AppLotteryRulesRespVO rules = new AppLotteryRulesRespVO();
            rules.setActivityName(activity.getTitle());
            rules.setRulesText(activity.getDescription());
            rules.setDailyFreeCount(lotteryRecordService.getDailyFreeCap(userId));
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
            int size = limit != null && limit > 0 ? Math.min(limit, 50) : 10;
            // 多取一些再过滤「再来一次/谢谢参与」，保证名单有展示内容
            List<LotteryRecordDO> recentWinners = getRecentWinners((long) Math.max(size * 3, 30)).stream()
                    .filter(this::isDisplayableWinner)
                    .limit(size)
                    .toList();
            Map<Long, MemberUserRespDTO> userMap = loadWinnerUsers(recentWinners);
            List<AppWinnerRespVO> result = recentWinners.stream()
                    .map(r -> buildWinnerRespVO(r, userMap.get(r.getUserId())))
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

    @GetMapping("/my/valid-cards")
    @Operation(summary = "个人中奖当前有效卡片（卡券，未使用且未过期）")
    public CommonResult<PageResult<AppUserCouponRespVO>> getMyValidCards(@Valid AppUserCouponPageReqVO pageReqVO) {
        return success(takeoutCouponService.getMyValidCoupons(getLoginUserId(), pageReqVO));
    }

    @GetMapping("/my/expired-cards")
    @Operation(summary = "个人已使用/已过期卡片（过期或使用后保留30天）")
    public CommonResult<PageResult<AppUserCouponRespVO>> getMyExpiredCards(@Valid AppUserCouponPageReqVO pageReqVO) {
        return success(takeoutCouponService.getMyInvalidCoupons(getLoginUserId(), pageReqVO));
    }

    @GetMapping("/my/points")
    @Operation(summary = "个人有效积分与已用积分（balance / usedTotal）")
    public CommonResult<AppPointsSummaryRespVO> getMyLotteryPoints() {
        return success(takeoutPointsService.getSummary(getLoginUserId()));
    }

    @GetMapping("/check-eligibility")
    @Operation(summary = "检查是否可抽奖（与剩余次数同源）")
    public CommonResult<java.util.Map<String, Object>> checkEligibility() {
        Long userId = getLoginUserId();
        LotteryActivityDO activity = getActiveActivity();
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        if (activity == null) {
            result.put("eligible", false);
            result.put("remainingChances", 0);
            result.put("totalChances", LotteryRecordService.DAILY_FREE_CAP);
            result.put("message", "当前没有进行中的抽奖活动");
            return success(result);
        }
        int remaining = lotteryRecordService.getRemainingChances(userId, activity.getId());
        boolean eligible = lotteryRecordService.canUserLottery(userId, activity.getId(), 1)
                || lotteryRecordService.canUserLottery(userId, activity.getId(), 2);
        result.put("eligible", eligible);
        result.put("remainingChances", remaining);
        result.put("totalChances", lotteryRecordService.getDailyFreeCap(userId));
        result.put("message", eligible ? "可以抽奖" : "今日抽奖次数已用完");
        return success(result);
    }

    @GetMapping("/today-count")
    @Operation(summary = "获得今日剩余抽奖次数（与 config.remainingChances 一致）")
    public CommonResult<Integer> getTodayLotteryCount() {
        Long userId = getLoginUserId();
        try {
            LotteryActivityDO activity = getActiveActivity();
            if (activity == null) {
                // 无活动时与 config 默认额度对齐：未登录/无活动展示普通初始 1
                return success(userId == null ? LotteryRecordService.DAILY_FREE_CAP : 0);
            }
            return success(lotteryRecordService.getRemainingChances(userId, activity.getId()));
        } catch (Exception e) {
            log.error("获取今日抽奖次数失败，用户ID: {}", userId, e);
            return success(LotteryRecordService.DAILY_FREE_CAP);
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

    /**
     * 解析抽奖消耗类型：
     * - 明确要广告次数且广告仍可用 → 2
     * - 否则优先免费（1）；前端误传 drawType=2 但免费还有余时，不拦截
     */
    private int resolveLotteryType(AppLotteryDrawReqVO drawReqVO, Long userId, Long activityId) {
        boolean wantAd = Boolean.TRUE.equals(drawReqVO.getUseAdReward())
                || (drawReqVO.getDrawType() != null && drawReqVO.getDrawType() == 2);
        if (wantAd && lotteryRecordService.canUserLottery(userId, activityId, 2)) {
            return 2;
        }
        // 付费已禁用；其余一律走免费额度
        if (drawReqVO.getDrawType() != null && drawReqVO.getDrawType() == 3) {
            return 3;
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

    private List<PrizeConfigDTO> resolveDisplayPrizes(LotteryActivityDO activity) {
        // 转盘展示一律用内置顺序；活动配置仅覆盖概率等运行参数（抽奖侧合并）
        return LotteryBuiltinPrizes.defaultPrizeConfigs();
    }

    /**
     * 构建抽奖奖项
     */
    private AppLotteryConfigRespVO.LotteryAward buildLotteryAward(PrizeConfigDTO prizeConfig) {
        return AppLotteryConfigRespVO.LotteryAward.builder()
                .id(prizeConfig.getPrizeId() != null ? prizeConfig.getPrizeId() : 0)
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
        return LotteryBuiltinPrizes.defaultRules();
    }

    /**
     * 计算下次免费时间
     */
    private LocalDateTime calculateNextFreeTime(Long userId, LotteryActivityDO activity) {
        if (activity == null || userId == null) {
            return null;
        }
        if (lotteryRecordService.getRemainingChances(userId, activity.getId()) > 0) {
            return null;
        }
        return LocalDateTime.now().plusDays(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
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
        List<AppLotteryConfigRespVO.LotteryAward> awards = LotteryBuiltinPrizes.defaultPrizeConfigs().stream()
                .map(this::buildLotteryAward)
                .toList();
        return AppLotteryConfigRespVO.builder()
                .activityId(1L)
                .activityName("幸运大转盘")
                .awards(awards)
                .rules(LotteryBuiltinPrizes.defaultRules())
                .remainingChances(LotteryRecordService.DAILY_FREE_CAP)
                .totalChances(LotteryRecordService.DAILY_FREE_CAP)
                .paidLotteryPrice(0)
                .nextFreeTime(null)
                .status(1)
                .build();
    }

    /** 中奖名单只展示真实奖品（排除谢谢参与 / 再来一次 / 开始） */
    private boolean isDisplayableWinner(LotteryRecordDO record) {
        if (record == null || record.getIsWinning() == null || record.getIsWinning() != 1) {
            return false;
        }
        String type = record.getPrizeType();
        if (type == null) {
            return false;
        }
        return switch (type.toUpperCase()) {
            case "CASH", "COUPON", "GIFT", "POINTS" -> true;
            default -> false;
        };
    }

    /**
     * 从记录 prizeDetail 解析转盘奖项 ID；缺失时按类型回退
     */
    private Long resolvePrizeId(LotteryRecordDO record) {
        if (record == null) {
            return (long) LotteryBuiltinPrizes.PRIZE_THANKS;
        }
        Map<String, Object> detail = record.getPrizeDetail();
        if (detail != null && detail.get("prizeId") != null) {
            try {
                return Long.valueOf(String.valueOf(detail.get("prizeId")));
            } catch (Exception ignored) {
                // fall through
            }
        }
        String type = record.getPrizeType() != null ? record.getPrizeType().toUpperCase() : "";
        return switch (type) {
            case "CASH" -> (long) LotteryBuiltinPrizes.PRIZE_CASH_12;
            case "COUPON" -> {
                Integer v = record.getPrizeValue();
                if (v != null && v == 90) {
                    yield (long) LotteryBuiltinPrizes.PRIZE_DISCOUNT_90;
                }
                if (v != null && v == 85) {
                    yield (long) LotteryBuiltinPrizes.PRIZE_DISCOUNT_85;
                }
                yield (long) LotteryBuiltinPrizes.PRIZE_DISCOUNT_95;
            }
            case "GIFT" -> (long) LotteryBuiltinPrizes.PRIZE_GIFT;
            case "POINTS" -> (long) LotteryBuiltinPrizes.PRIZE_POINT_1;
            case "AGAIN" -> (long) LotteryBuiltinPrizes.PRIZE_AGAIN;
            default -> (long) LotteryBuiltinPrizes.PRIZE_THANKS;
        };
    }

    private Map<Long, MemberUserRespDTO> loadWinnerUsers(List<LotteryRecordDO> records) {
        List<Long> userIds = records.stream()
                .map(LotteryRecordDO::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        try {
            return memberUserApi.getUserMap(userIds);
        } catch (Exception e) {
            log.warn("[loadWinnerUsers] 批量获取会员失败 ids={}", userIds, e);
            return Collections.emptyMap();
        }
    }

    private String resolveWinnerAvatar(MemberUserRespDTO user) {
        if (user != null && StrUtil.isNotBlank(user.getAvatar())) {
            return user.getAvatar().trim();
        }
        return DEFAULT_WINNER_AVATAR;
    }

    /**
     * 构建中奖者响应VO（头像优先用会员真实 avatar）
     */
    private AppWinnerRespVO buildWinnerRespVO(LotteryRecordDO record, MemberUserRespDTO user) {
        AppWinnerRespVO winner = new AppWinnerRespVO();
        winner.setId(record.getId());
        winner.setUserNickname(maskUserNickname(record.getUserId()));
        winner.setPrizeName(record.getPrizeName());
        winner.setPrizeTypeCode(record.getPrizeType());
        winner.setPrizeId(resolvePrizeId(record));
        // 兼容旧字段：1=有奖，勿再 Integer.valueOf(字符串类型) 否则整表名单抛错变空
        winner.setPrizeType(1);
        winner.setWinTime(record.getCreateTime());

        winner.setName(maskUserNickname(record.getUserId()));
        winner.setImg(List.of(resolveWinnerAvatar(user)));
        winner.setWinningName(record.getPrizeName());
        LocalDateTime winAt = record.getCreateTime() != null ? record.getCreateTime() : LocalDateTime.now();
        winner.setWinningTime(winAt.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        return winner;
    }

    /**
     * 构建抽奖结果响应VO
     */
    private AppLotteryResultRespVO buildLotteryResultRespVO(LotteryRecordDO record) {
        AppLotteryResultRespVO result = new AppLotteryResultRespVO();
        boolean winning = record.getIsWinning() != null && record.getIsWinning() == 1
                && !"NONE".equalsIgnoreCase(record.getPrizeType())
                && !"AGAIN".equalsIgnoreCase(record.getPrizeType());
        result.setSuccess(winning);
        result.setWinning(winning);
        result.setPrizeId(resolvePrizeId(record));
        result.setPrizeType(winning ? 1 : 0);
        result.setPrizeTypeCode(record.getPrizeType());
        result.setPrizeName(record.getPrizeName());
        result.setPrizeValue(record.getPrizeValue());
        result.setRecordId(record.getId());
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