package cn.iocoder.yudao.module.takeout.controller.app.config;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.app.config.vo.AppTakeoutConfigRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.config.vo.AppCarouselRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.config.vo.AppMealTimeRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.config.HomepageConfigDO;
import cn.iocoder.yudao.module.takeout.service.config.HomepageConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.ArrayList;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 App - 外卖配置")
@RestController
@RequestMapping("/takeout/config")
@Validated
@Slf4j
public class AppTakeoutConfigController {

    @Value("${yudao.tencent-lbs-key:}")
    private String tencentLbsKey;

    @Resource
    private HomepageConfigService homepageConfigService;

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
        
        // 预订天数配置
        config.setMaxAdvanceOrderDays(7);   // 最多提前7天预订
        config.setMinAdvanceOrderHours(2);  // 至少提前2小时预订
        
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
    public CommonResult<List<AppCarouselRespVO>> getCarousel() {
        // 配置类型：1-轮播图
        List<HomepageConfigDO> configList = homepageConfigService.getActiveConfigsByType(1);
        
        List<AppCarouselRespVO> result = configList.stream()
                .map(config -> {
                    AppCarouselRespVO vo = new AppCarouselRespVO();
                    vo.setId(config.getId());
                    vo.setTitle("轮播图" + config.getId()); // 使用默认标题
                    vo.setImageUrl(parseConfigData(config.getConfigData(), "imageUrl", "")); // 从JSON中解析
                    vo.setLinkUrl(parseConfigData(config.getConfigData(), "linkUrl", ""));
                    vo.setLinkType(parseConfigDataInt(config.getConfigData(), "linkType", 1));
                    vo.setSortOrder(config.getSortOrder());
                    return vo;
                })
                .toList();
        
        return success(result);
    }

    @GetMapping("/about-us")
    @Operation(summary = "获得关于我们信息")
    public CommonResult<String> getAboutUs() {
        // 配置类型：2-关于我们
        List<HomepageConfigDO> configList = homepageConfigService.getActiveConfigsByType(2);
        
        if (!configList.isEmpty()) {
            // 取第一个有效的关于我们配置
            return success(parseConfigData(configList.get(0).getConfigData(), "content", ""));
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
    public CommonResult<String> getPrivacyAgreement() {
        // 配置类型：3-隐私协议
        List<HomepageConfigDO> configList = homepageConfigService.getActiveConfigsByType(3);
        
        if (!configList.isEmpty()) {
            return success(parseConfigData(configList.get(0).getConfigData(), "content", ""));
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
    public CommonResult<String> getOrderingTips() {
        // 配置类型：4-点餐须知
        List<HomepageConfigDO> configList = homepageConfigService.getActiveConfigsByType(4);
        
        if (!configList.isEmpty()) {
            return success(parseConfigData(configList.get(0).getConfigData(), "content", ""));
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
    public CommonResult<List<AppMealTimeRespVO>> getMealTimes() {
        List<AppMealTimeRespVO> mealTimes = new ArrayList<>();
        
        // 午餐时段
        AppMealTimeRespVO lunch = new AppMealTimeRespVO();
        lunch.setTimeSlot(1);
        lunch.setTimeSlotName("午餐");
        lunch.setOrderStartTime("09:00");
        lunch.setOrderEndTime("11:30");
        lunch.setPickupStartTime("11:40");
        lunch.setPickupEndTime("12:30");
        lunch.setAdvanceHours(2);
        lunch.setEnabled(true);
        mealTimes.add(lunch);
        
        // 晚餐时段
        AppMealTimeRespVO dinner = new AppMealTimeRespVO();
        dinner.setTimeSlot(2);
        dinner.setTimeSlotName("晚餐");
        dinner.setOrderStartTime("14:00");
        dinner.setOrderEndTime("17:30");
        dinner.setPickupStartTime("17:50");
        dinner.setPickupEndTime("18:20");
        dinner.setAdvanceHours(2);
        dinner.setEnabled(true);
        mealTimes.add(dinner);
        
        return success(mealTimes);
    }

    /**
     * 从JSON配置数据中解析字符串值
     */
    private String parseConfigData(String configData, String key, String defaultValue) {
        // 这里简化处理，实际应该使用JSON库解析
        if (configData == null || configData.isEmpty()) {
            return defaultValue;
        }
        // 简单的JSON解析（实际项目中应使用Jackson等库）
        try {
            if (configData.contains("\"" + key + "\"")) {
                String searchKey = "\"" + key + "\":\"";
                int start = configData.indexOf(searchKey);
                if (start != -1) {
                    start += searchKey.length();
                    int end = configData.indexOf("\"", start);
                    if (end != -1) {
                        return configData.substring(start, end);
                    }
                }
            }
        } catch (Exception e) {
            log.warn("解析配置数据失败: {}", configData, e);
        }
        return defaultValue;
    }

    /**
     * 从JSON配置数据中解析整数值
     */
    private Integer parseConfigDataInt(String configData, String key, Integer defaultValue) {
        String value = parseConfigData(configData, key, String.valueOf(defaultValue));
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

}