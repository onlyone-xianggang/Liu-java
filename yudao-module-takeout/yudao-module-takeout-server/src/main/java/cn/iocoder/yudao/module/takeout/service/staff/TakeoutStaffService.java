package cn.iocoder.yudao.module.takeout.service.staff;

import cn.iocoder.yudao.module.takeout.controller.app.staff.vo.AppStaffMealTicketRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.staff.vo.AppStaffOrderRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.staff.vo.AppStaffProcurementStatRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderDO;

import java.time.LocalDate;
import java.util.List;

/**
 * 店主/配送员工作台
 */
public interface TakeoutStaffService {

    List<AppStaffOrderRespVO> getStaffOrderList(Long userId, Long merchantId, Integer status);

    void releaseMeal(Long userId, Long orderId);

    void markDelivered(Long userId, Long orderId);

    void markDeliveredByPickupCode(Long userId, Long merchantId, String pickupCode);

    AppStaffOrderRespVO getOrderByPickupCode(Long userId, Long merchantId, String pickupCode);

    List<AppStaffMealTicketRespVO> getMealTickets(Long userId, Long merchantId, LocalDate expectedDate, Integer mealType);

    AppStaffProcurementStatRespVO getProcurementStats(Long userId, Long merchantId, LocalDate expectedDate, Integer mealType);

}
