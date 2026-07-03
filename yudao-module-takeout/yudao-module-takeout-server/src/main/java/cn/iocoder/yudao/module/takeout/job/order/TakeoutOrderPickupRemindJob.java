package cn.iocoder.yudao.module.takeout.job.order;

import cn.iocoder.yudao.framework.tenant.core.job.TenantJob;
import cn.iocoder.yudao.module.takeout.service.order.OrderService;
import com.xxl.job.core.handler.annotation.XxlJob;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * 取餐截止前提醒 Job
 */
@Component
public class TakeoutOrderPickupRemindJob {

    @Resource
    private OrderService orderService;

    @XxlJob("takeoutOrderPickupRemindJob")
    @TenantJob
    public String execute() {
        int count = orderService.sendPickupRemindersBySystem();
        return String.format("取餐提醒 %s 条", count);
    }

}
