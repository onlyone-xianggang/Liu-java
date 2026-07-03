package cn.iocoder.yudao.module.takeout.service.points;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.app.points.vo.AppPointsLogPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.points.vo.AppPointsLogRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.points.vo.AppPointsSummaryRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderDO;

public interface TakeoutPointsService {

    AppPointsSummaryRespVO getSummary(Long userId);

    PageResult<AppPointsLogRespVO> getLogPage(Long userId, AppPointsLogPageReqVO pageReqVO);

    void addPoints(Long userId, Integer points, String source, Long relatedOrderId, String bizId);

    PointsDeductCalcResult calcDeductAmount(Long userId, int orderAmountAfterCoupon, Integer requestUsePoints);

    void usePoints(Long userId, Integer points, Long orderId);

    void restorePointsOnCancel(Long userId, Long orderId);

    void grantOrderCompletePoints(OrderDO order);

}
