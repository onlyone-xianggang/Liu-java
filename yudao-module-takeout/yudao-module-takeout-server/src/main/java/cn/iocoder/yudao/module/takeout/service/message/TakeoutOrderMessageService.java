package cn.iocoder.yudao.module.takeout.service.message;

import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderDO;

/**
 * 外卖订单消息通知
 */
public interface TakeoutOrderMessageService {

    /**
     * 制作完成 → 待取餐通知
     */
    void sendOrderReadyMessage(OrderDO order);

    /**
     * 取餐截止前提醒
     */
    void sendPickupRemindMessage(OrderDO order);

}
