package cn.iocoder.yudao.module.takeout.controller.app.config.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "用户 App - 外卖配置 Response VO")
@Data
public class AppTakeoutConfigRespVO {

    // ========== 地图配置 ==========

    @Schema(description = "腾讯地图 KEY", example = "ABCDE-123456")
    private String tencentLbsKey;

    // ========== 配送配置 ==========

    @Schema(description = "是否开启配送", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean deliveryEnabled;

    @Schema(description = "是否开启自提", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean pickupEnabled;

    // ========== 时间配置 ==========

    @Schema(description = "午餐开始接单时间", example = "09:00")
    private String lunchOrderStartTime;

    @Schema(description = "午餐截止接单时间", example = "11:30")
    private String lunchOrderEndTime;

    @Schema(description = "午餐取餐开始时间", example = "11:40")
    private String lunchPickupStartTime;

    @Schema(description = "午餐取餐结束时间", example = "12:30")
    private String lunchPickupEndTime;

    @Schema(description = "晚餐开始接单时间", example = "14:00")
    private String dinnerOrderStartTime;

    @Schema(description = "晚餐截止接单时间", example = "17:30")
    private String dinnerOrderEndTime;

    @Schema(description = "晚餐取餐开始时间", example = "17:50")
    private String dinnerPickupStartTime;

    @Schema(description = "晚餐取餐结束时间", example = "18:20")
    private String dinnerPickupEndTime;

    // ========== 预订配置 ==========

    @Schema(description = "最多提前预订天数", example = "7")
    private Integer maxAdvanceOrderDays;

    @Schema(description = "至少提前预订小时数", example = "2")
    private Integer minAdvanceOrderHours;

    // ========== 支付配置 ==========

    @Schema(description = "支付超时时间（分钟）", example = "30")
    private Integer paymentTimeout;

    @Schema(description = "支持的支付方式", example = "[\"wxpay\", \"alipay\"]")
    private List<String> supportedPayMethods;

    // ========== 联系方式 ==========

    @Schema(description = "客服电话", example = "400-123-4567")
    private String customerServicePhone;

    // ========== 版本配置 ==========

    @Schema(description = "当前应用版本", example = "1.0.0")
    private String appVersion;

    @Schema(description = "最低支持版本", example = "1.0.0")
    private String minAppVersion;

    @Schema(description = "是否强制更新", example = "false")
    private Boolean forceUpdate;

    // ========== 营销配置 ==========

    @Schema(description = "是否开启优惠券", example = "true")
    private Boolean couponEnabled;

    @Schema(description = "是否开启积分", example = "true")
    private Boolean pointsEnabled;

    @Schema(description = "是否开启抽奖", example = "true")
    private Boolean lotteryEnabled;

    // ========== 其他配置 ==========

    @Schema(description = "首页轮播图", example = "[\"https://www.iocoder.cn/banner1.jpg\"]")
    private List<String> bannerUrls;

    @Schema(description = "公告信息", example = "[\"欢迎使用外卖系统\"]")
    private List<String> announcements;

    @Schema(description = "帮助文档URL", example = "https://www.iocoder.cn/help")
    private String helpUrl;

    @Schema(description = "隐私政策URL", example = "https://www.iocoder.cn/privacy")
    private String privacyPolicyUrl;

    @Schema(description = "用户协议URL", example = "https://www.iocoder.cn/terms")
    private String termsOfServiceUrl;

}