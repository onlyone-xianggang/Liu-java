package cn.iocoder.yudao.module.takeout.job.order;

import cn.iocoder.yudao.framework.tenant.core.job.TenantJob;
import cn.iocoder.yudao.module.takeout.service.order.OrderService;
import com.xxl.job.core.handler.annotation.XxlJob;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * 已送达订单自动确认取餐 Job
 * <p>
 * 配送员确认送达后：超过取餐截止时刻，或送达满 3 小时仍未确认，则自动完成。
 */
@Component
public class TakeoutOrderAutoConfirmJob {

    @Resource
    private OrderService orderService;

    @XxlJob("takeoutOrderAutoConfirmJob")
    @TenantJob
    public String execute() {
        int count = orderService.autoConfirmDeliveredOrders();
        return String.format("自动确认取餐 %s 个", count);
    }

}
