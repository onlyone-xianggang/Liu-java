package cn.iocoder.yudao.module.takeout.job.order;

import cn.iocoder.yudao.framework.tenant.core.job.TenantJob;
import cn.iocoder.yudao.module.takeout.service.order.OrderService;
import com.xxl.job.core.handler.annotation.XxlJob;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * 外卖订单超时未取 Job（待取餐 → 超时未取）
 */
@Component
public class TakeoutOrderPickupTimeoutJob {

    @Resource
    private OrderService orderService;

    @XxlJob("takeoutOrderPickupTimeoutJob")
    @TenantJob
    public String execute() {
        int count = orderService.timeoutUnpickedOrdersBySystem();
        return String.format("超时未取订单 %s 个", count);
    }

}
