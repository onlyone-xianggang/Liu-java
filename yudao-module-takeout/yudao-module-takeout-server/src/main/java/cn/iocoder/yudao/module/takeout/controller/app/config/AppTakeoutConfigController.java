package cn.iocoder.yudao.module.takeout.controller.app.config;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.takeout.controller.app.config.vo.AppTakeoutConfigRespVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 App - 外卖配置")
@RestController
@RequestMapping("/takeout/config")
@Validated
@Slf4j
public class AppTakeoutConfigController {

    @Value("${yudao.tencent-lbs-key:}")
    private String tencentLbsKey;

    @GetMapping("/get")
    @Operation(summary = "获得外卖配置")
    @PreAuthorize("@ss.hasPermission('', '')")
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

}