package cn.iocoder.yudao.module.takeout.job.order;

import cn.iocoder.yudao.framework.tenant.core.job.TenantJob;
import cn.iocoder.yudao.module.takeout.service.order.OrderService;
import com.xxl.job.core.handler.annotation.XxlJob;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * 外卖订单支付超时自动取消 Job
 */
@Component
public class TakeoutOrderAutoCancelJob {

    @Resource
    private OrderService orderService;

    @XxlJob("takeoutOrderAutoCancelJob")
    @TenantJob
    public String execute() {
        int count = orderService.cancelOrderBySystem();
        return String.format("过期订单 %s 个", count);
    }

}
