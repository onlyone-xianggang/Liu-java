package cn.iocoder.yudao.module.takeout.controller.app.config;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.app.config.vo.AppTakeoutConfigRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.config.vo.AppCarouselRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.config.vo.AppMealTimeRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.config.HomepageConfigDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.schedule.MerchantScheduleDO;
import cn.iocoder.yudao.module.takeout.service.config.HomepageConfigService;
import cn.iocoder.yudao.module.takeout.service.config.TakeoutConfigService;
import cn.iocoder.yudao.module.takeout.service.schedule.MerchantScheduleService;
import cn.iocoder.yudao.module.takeout.service.schedule.MerchantScheduleValidateService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.format.annotation.DateTimeFormat;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 App - 外卖配置")
@RestController
@RequestMapping("/takeout/config")
@Validated
@Slf4j
@PermitAll
public class AppTakeoutConfigController {

    @Value("${yudao.tencent-lbs-key:}")
    private String tencentLbsKey;

    @Resource
    private HomepageConfigService homepageConfigService;

    @Resource
    private TakeoutConfigService takeoutConfigService;

    @Resource
    private MerchantScheduleService merchantScheduleService;

    @Resource
    private MerchantScheduleValidateService merchantScheduleValidateService;

    private static final long DEFAULT_MERCHANT_ID = 1L;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @GetMapping("/get")
    @Operation(summary = "获得外卖配置")
    public CommonResult<AppTakeoutConfigRespVO> getTakeoutConfig() {
        AppTakeoutConfigRespVO config = new AppTakeoutConfigRespVO();
        
        // 地图配置
        config.setTencentLbsKey(tencentLbsKey);
        
        // 业务配置
        config.setDeliveryEnabled(true); // 是否开启配送
        config.setPickupEnabled(true);   // 是否开启自提
        
        // 订餐时间配置
        config.setLunchOrderStartTime("09:00");
        config.setLunchOrderEndTime("11:30");
        config.setLunchPickupStartTime("11:40");
        config.setLunchPickupEndTime("12:30");
        
        config.setDinnerOrderStartTime("14:00");
        config.setDinnerOrderEndTime("17:30");
        config.setDinnerPickupStartTime("17:50");
        config.setDinnerPickupEndTime("18:20");
        
        // 预订天数配置（从商家接单规则读取，可后台配置 takeout_merchant_schedule.order_before_days）
        int maxAdvanceDays = resolveMaxAdvanceOrderDays(DEFAULT_MERCHANT_ID);
        config.setMaxAdvanceOrderDays(maxAdvanceDays);
        config.setMinAdvanceOrderHours(2);  // 至少提前2小时预订（当日下单窗口由 start_time/end_time 控制）
        
        // 支付配置
        config.setPaymentTimeout(30); // 支付超时时间（分钟）
        config.setSupportedPayMethods(List.of("wxpay", "alipay")); // 支持的支付方式
        
        // 其他配置
        config.setCustomerServicePhone("400-123-4567");
        config.setAppVersion("1.0.0");
        config.setMinAppVersion("1.0.0");
        config.setForceUpdate(false);
        
        // 营销配置
        config.setCouponEnabled(true);
        config.setPointsEnabled(true);
        config.setLotteryEnabled(true);
        
        return success(config);
    }

    @GetMapping("/carousel")
    @Operation(summary = "获得轮播图配置")
    @Parameter(name = "merchantId", description = "商家ID", example = "1")
    public CommonResult<List<AppCarouselRespVO>> getCarousel(
            @RequestParam(value = "merchantId", defaultValue = "1") Long merchantId) {
        String configValue = takeoutConfigService.getConfigValueWithFallback(merchantId, "carousel");
        List<AppCarouselRespVO> result = parseCarouselConfig(configValue);
        if (!result.isEmpty()) {
            return success(result);
        }
        // 兼容旧数据：homepage_config 轮播（config_type=1, images 数组）
        List<HomepageConfigDO> configList = homepageConfigService.getHomepageConfigListByMerchantAndType(merchantId, 1);
        result = parseHomepageCarouselConfigs(configList);
        return success(result);
    }

    @GetMapping("/about-us")
    @Operation(summary = "获得关于我们信息")
    @Parameter(name = "merchantId", description = "商家ID", example = "1")
    public CommonResult<String> getAboutUs(
            @RequestParam(value = "merchantId", defaultValue = "1") Long merchantId) {
        String content = takeoutConfigService.getConfigValueWithFallback(merchantId, "about_us");
        if (content != null && !content.isBlank()) {
            return success(content);
        }
        // 返回默认内容
        String defaultContent = "欢迎使用我们的外卖服务！\n\n" +
                "我们致力于为您提供新鲜、美味的餐饮体验。" +
                "所有菜品均采用优质食材，由专业厨师精心制作。\n\n" +
                "服务时间：\n" +
                "午餐：11:40-12:30\n" +
                "晚餐：17:50-18:20\n\n" +
                "联系方式：400-123-4567";
        
        return success(defaultContent);
    }

    @GetMapping("/privacy")
    @Operation(summary = "获得隐私协议")
    @Parameter(name = "merchantId", description = "商家ID", example = "1")
    public CommonResult<String> getPrivacyAgreement(
            @RequestParam(value = "merchantId", defaultValue = "1") Long merchantId) {
        String content = takeoutConfigService.getConfigValueWithFallback(merchantId, "privacy");
        if (content != null && !content.isBlank()) {
            return success(content);
        }
        // 返回默认隐私协议
        String defaultPrivacy = "隐私保护协议\n\n" +
                "1. 信息收集\n" +
                "我们仅收集为您提供服务所必需的信息，包括姓名、手机号码、配送地址等。\n\n" +
                "2. 信息使用\n" +
                "您的个人信息仅用于订单处理、配送服务和客户支持。\n\n" +
                "3. 信息保护\n" +
                "我们采取适当的技术和管理措施保护您的个人信息安全。\n\n" +
                "4. 信息共享\n" +
                "未经您同意，我们不会向第三方分享您的个人信息。";
        
        return success(defaultPrivacy);
    }

    @GetMapping("/ordering-tips")
    @Operation(summary = "获得点餐须知")
    @Parameter(name = "merchantId", description = "商家ID", example = "1")
    public CommonResult<String> getOrderingTips(
            @RequestParam(value = "merchantId", defaultValue = "1") Long merchantId) {
        String content = takeoutConfigService.getConfigValueWithFallback(merchantId, "ordering_tips");
        if (content != null && !content.isBlank()) {
            return success(content);
        }
        // 返回默认点餐须知
        String defaultTips = "点餐须知\n\n" +
                "1. 请至少提前2小时预订，以便我们为您准备新鲜美味的餐品。\n\n" +
                "2. 午餐取餐时间：11:40-12:30\n" +
                "   晚餐取餐时间：17:50-18:20\n\n" +
                "3. 请按时到指定取餐点领取餐品，逾期不候。\n\n" +
                "4. 如需取消订单，请在取餐前至少1小时联系客服。\n\n" +
                "5. 客服电话：400-123-4567";
        
        return success(defaultTips);
    }

    @GetMapping("/meal-times")
    @Operation(summary = "获得用餐时间配置")
    @Parameter(name = "merchantId", description = "商家ID", example = "1")
    @Parameter(name = "expectedDate", description = "取餐日期（用于特殊日期覆盖与名额统计）", example = "2026-05-26")
    public CommonResult<List<AppMealTimeRespVO>> getMealTimes(
            @RequestParam(value = "merchantId", defaultValue = "1") Long merchantId,
            @RequestParam(value = "expectedDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expectedDate) {
        LocalDate queryDate = expectedDate != null ? expectedDate : LocalDate.now();
        List<MerchantScheduleDO> schedules = merchantScheduleService.getMerchantScheduleListByMerchantId(merchantId);
        List<AppMealTimeRespVO> mealTimes = schedules.stream()
                .filter(schedule -> schedule.getMealType() != null)
                .sorted(Comparator.comparing(MerchantScheduleDO::getMealType))
                .map(schedule -> {
                    MerchantScheduleDO effective = merchantScheduleValidateService.findEffectiveScheduleOrNull(
                            merchantId, schedule.getMealType(), queryDate);
                    if (effective == null) {
                        AppMealTimeRespVO disabled = buildMealTimeRespVO(schedule, merchantId, queryDate);
                        disabled.setEnabled(false);
                        return disabled;
                    }
                    return buildMealTimeRespVO(effective, merchantId, queryDate);
                })
                .toList();
        if (!mealTimes.isEmpty()) {
            return success(mealTimes);
        }
        return success(buildDefaultMealTimes());
    }

    private AppMealTimeRespVO buildMealTimeRespVO(MerchantScheduleDO schedule, Long merchantId, LocalDate expectedDate) {
        AppMealTimeRespVO vo = new AppMealTimeRespVO();
        Integer mealType = schedule.getMealType();
        vo.setTimeSlot(mealType);
        vo.setTimeSlotName(mealType != null && mealType == 2 ? "晚餐" : "午餐");
        vo.setOrderStartTime(formatLocalTime(schedule.getStartTime(), mealType == 2 ? "14:00" : "09:00"));
        vo.setOrderEndTime(formatLocalTime(schedule.getEndTime(), mealType == 2 ? "17:30" : "11:30"));
        vo.setPickupStartTime(formatLocalTime(schedule.getOpenHours(), mealType == 2 ? "17:50" : "11:40"));
        vo.setPickupEndTime(mealType != null && mealType == 2 ? "18:20" : "12:30");
        vo.setOrderBeforeDays(schedule.getOrderBeforeDays() != null ? schedule.getOrderBeforeDays() : 2);
        vo.setAdvanceHours(schedule.getOrderBeforeDays() != null && schedule.getOrderBeforeDays() > 0
                ? schedule.getOrderBeforeDays() * 24 : 2);
        vo.setMaxOrders(schedule.getMaxOrders());
        if (schedule.getMaxOrders() != null && schedule.getMaxOrders() > 0) {
            Integer remaining = merchantScheduleValidateService.getRemainingOrderQuota(
                    merchantId, mealType, expectedDate);
            vo.setRemainingOrders(remaining);
            vo.setOrderCount(remaining != null ? schedule.getMaxOrders() - remaining : null);
        }
        vo.setEnabled(true);
        return vo;
    }

    private String formatLocalTime(LocalTime time, String defaultValue) {
        return time != null ? time.format(TIME_FORMATTER) : defaultValue;
    }

    private List<AppMealTimeRespVO> buildDefaultMealTimes() {
        List<AppMealTimeRespVO> mealTimes = new ArrayList<>();

        AppMealTimeRespVO lunch = new AppMealTimeRespVO();
        lunch.setTimeSlot(1);
        lunch.setTimeSlotName("午餐");
        lunch.setOrderStartTime("09:00");
        lunch.setOrderEndTime("11:30");
        lunch.setPickupStartTime("11:40");
        lunch.setPickupEndTime("12:30");
        lunch.setOrderBeforeDays(2);
        lunch.setAdvanceHours(2);
        lunch.setEnabled(true);
        mealTimes.add(lunch);

        AppMealTimeRespVO dinner = new AppMealTimeRespVO();
        dinner.setTimeSlot(2);
        dinner.setTimeSlotName("晚餐");
        dinner.setOrderStartTime("14:00");
        dinner.setOrderEndTime("17:30");
        dinner.setPickupStartTime("17:50");
        dinner.setPickupEndTime("18:20");
        dinner.setOrderBeforeDays(2);
        dinner.setAdvanceHours(2);
        dinner.setEnabled(true);
        mealTimes.add(dinner);

        return mealTimes;
    }

    private int resolveMaxAdvanceOrderDays(Long merchantId) {
        List<MerchantScheduleDO> schedules = merchantScheduleService.getMerchantScheduleListByMerchantId(merchantId);
        if (schedules == null || schedules.isEmpty()) {
            return 2;
        }
        return schedules.stream()
                .map(MerchantScheduleDO::getOrderBeforeDays)
                .filter(days -> days != null && days > 0)
                .max(Integer::compareTo)
                .orElse(2);
    }

    /**
     * 从Map配置数据中解析字符串值
     */
    private String parseConfigData(Map<String, Object> configData, String key, String defaultValue) {
        if (configData == null) {
            return defaultValue;
        }
        try {
            Object value = configData.get(key);
            return value != null ? value.toString() : defaultValue;
        } catch (Exception e) {
            log.warn("解析配置数据失败: {}", configData, e);
            return defaultValue;
        }
    }

    /**
     * 从Map配置数据中解析整数值
     */
    private Integer parseConfigDataInt(Map<String, Object> configData, String key, Integer defaultValue) {
        if (configData == null) {
            return defaultValue;
        }
        try {
            Object value = configData.get(key);
            if (value instanceof Number) {
                return ((Number) value).intValue();
            } else if (value instanceof String) {
                return Integer.parseInt((String) value);
            }
        } catch (Exception e) {
            log.warn("解析配置数据失败: {}", configData, e);
        }
        return defaultValue;
    }

    @SuppressWarnings("unchecked")
    private List<AppCarouselRespVO> parseHomepageCarouselConfigs(List<HomepageConfigDO> configList) {
        List<AppCarouselRespVO> result = new ArrayList<>();
        for (HomepageConfigDO config : configList) {
            Map<String, Object> configData = config.getConfigData();
            if (configData == null) {
                continue;
            }
            Object imagesObj = configData.get("images");
            if (imagesObj instanceof List<?> images && !images.isEmpty()) {
                for (int i = 0; i < images.size(); i++) {
                    Object item = images.get(i);
                    if (!(item instanceof Map<?, ?> map)) {
                        continue;
                    }
                    AppCarouselRespVO vo = new AppCarouselRespVO();
                    vo.setId(config.getId() * 100 + i);
                    vo.setTitle(readMapString(map, "title", "轮播图"));
                    vo.setImageUrl(readMapString(map, "url", readMapString(map, "imageUrl", "")));
                    vo.setLinkUrl(readMapString(map, "link", readMapString(map, "linkUrl", "")));
                    vo.setLinkType(readMapInt(map, "linkType", 1));
                    Object sort = map.get("sort");
                    vo.setSortOrder(sort instanceof Number ? ((Number) sort).intValue()
                            : (config.getSortOrder() != null ? config.getSortOrder() : i));
                    result.add(vo);
                }
                continue;
            }
            // 兼容扁平结构
            AppCarouselRespVO vo = new AppCarouselRespVO();
            vo.setId(config.getId());
            vo.setTitle(parseConfigData(configData, "title", "轮播图" + config.getId()));
            vo.setImageUrl(parseConfigData(configData, "imageUrl", ""));
            vo.setLinkUrl(parseConfigData(configData, "linkUrl", ""));
            vo.setLinkType(parseConfigDataInt(configData, "linkType", 1));
            vo.setSortOrder(config.getSortOrder());
            if (vo.getImageUrl() != null && !vo.getImageUrl().isBlank()) {
                result.add(vo);
            }
        }
        return result;
    }

    private String readMapString(Map<?, ?> map, String key, String defaultValue) {
        Object value = map.get(key);
        return value != null ? value.toString() : defaultValue;
    }

    private Integer readMapInt(Map<?, ?> map, String key, Integer defaultValue) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String str && !str.isBlank()) {
            try {
                return Integer.parseInt(str);
            } catch (NumberFormatException ignored) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    @SuppressWarnings("unchecked")
    private List<AppCarouselRespVO> parseCarouselConfig(String configValue) {
        if (configValue == null || configValue.isBlank()) {
            return List.of();
        }
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            List<Map<String, Object>> items = mapper.readValue(configValue, List.class);
            List<AppCarouselRespVO> result = new ArrayList<>();
            for (int i = 0; i < items.size(); i++) {
                Map<String, Object> item = items.get(i);
                AppCarouselRespVO vo = new AppCarouselRespVO();
                vo.setId((long) (i + 1));
                vo.setTitle(item.getOrDefault("title", "轮播图").toString());
                Object img = item.containsKey("img") ? item.get("img") : item.get("imageUrl");
                vo.setImageUrl(img != null ? img.toString() : "");
                Object link = item.containsKey("link") ? item.get("link") : item.get("linkUrl");
                vo.setLinkUrl(link != null ? link.toString() : "");
                vo.setLinkType(1);
                Object sort = item.get("sort");
                vo.setSortOrder(sort instanceof Number ? ((Number) sort).intValue() : i);
                result.add(vo);
            }
            return result;
        } catch (Exception e) {
            log.warn("解析轮播配置失败: {}", configValue, e);
            return List.of();
        }
    }

}