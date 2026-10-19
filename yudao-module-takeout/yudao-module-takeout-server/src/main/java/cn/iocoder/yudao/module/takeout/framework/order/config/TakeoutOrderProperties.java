package cn.iocoder.yudao.module.takeout.framework.order.config;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

import cn.iocoder.yudao.module.takeout.enums.TakeoutNotifyTemplateConstants;
import cn.iocoder.yudao.module.takeout.enums.TakeoutWxaSubscribeConstants;

@ConfigurationProperties(prefix = "yudao.takeout.order")
@Data
@Validated
public class TakeoutOrderProperties {

    private static final String PAY_APP_KEY_DEFAULT = "takeout";

    @NotEmpty(message = "Pay 应用标识不能为空")
    private String payAppKey = PAY_APP_KEY_DEFAULT;

    @NotNull(message = "支付超时时间不能为空")
    private Duration payExpireTime = Duration.ofMinutes(30);

    /** 订单完成赠送积分：每实付多少元赠 1 分，默认 10（即每满 10 元 1 积分） */
    private Integer pointGiveEveryYuan = 10;

    /** 取餐点默认搜索半径（公里） */
    private Double deliveryPointDefaultRadiusKm = 5.0;

    /** 当天午餐截止下单时刻（打包前，之后改点当晚晚餐+次日午餐） */
    private String lunchOrderCutoffTime = "09:40";

    /** 当天晚餐截止下单时刻（之后改点次日午餐+晚餐） */
    private String dinnerOrderCutoffTime = "16:40";

    /** 节假日接口，{year} 会被替换。默认 Timor 免费日历 */
    private String holidayYearUrl = "https://timor.tech/api/holiday/year/{year}";

    /** 午餐取餐截止时刻（超过后待取餐订单可标记为超时未取） */
    private String lunchPickupEndTime = "12:30";

    /** 晚餐取餐截止时刻 */
    private String dinnerPickupEndTime = "18:20";

    /** 取餐截止后宽限时间（仍允许取餐） */
    private Duration pickupGraceAfterEnd = Duration.ofMinutes(0);

    /** 取餐截止前多少分钟发送提醒 */
    private Duration pickupRemindBeforeEnd = Duration.ofMinutes(30);

    /** 已送达后超过该时长仍未确认取餐，系统自动完成（与取餐截止时间取先到者） */
    private Duration autoConfirmHoursAfterDelivered = Duration.ofHours(3);

    /** 是否开启站内信通知 */
    private Boolean notifyEnabled = true;

    /** 制作完成通知模板 */
    private String notifyTemplateOrderReady = TakeoutNotifyTemplateConstants.ORDER_READY;

    /** 取餐提醒模板 */
    private String notifyTemplatePickupRemind = TakeoutNotifyTemplateConstants.ORDER_PICKUP_REMIND;

    /** 是否开启微信小程序订阅消息 */
    private Boolean wxaSubscribeEnabled = false;

    /** 制作完成订阅消息模板标题 */
    private String wxaSubscribeTemplateTitleOrderReady = TakeoutWxaSubscribeConstants.ORDER_READY;

    /** 取餐提醒订阅消息模板标题 */
    private String wxaSubscribeTemplateTitlePickupRemind = TakeoutWxaSubscribeConstants.ORDER_PICKUP_REMIND;

    /** 订阅消息跳转页面 */
    private String wxaSubscribePage = "pages/takeout/order/order/index";

}
