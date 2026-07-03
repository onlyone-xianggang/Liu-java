package cn.iocoder.yudao.module.takeout.enums;

/**
 * 外卖微信小程序订阅消息模板标题（需与 system 后台「小程序订阅消息」配置一致）
 */
public interface TakeoutWxaSubscribeConstants {

    /** 制作完成 / 待取餐 */
    String ORDER_READY = "外卖取餐提醒";

    /** 取餐截止前提醒 */
    String ORDER_PICKUP_REMIND = "取餐截止提醒";

}
