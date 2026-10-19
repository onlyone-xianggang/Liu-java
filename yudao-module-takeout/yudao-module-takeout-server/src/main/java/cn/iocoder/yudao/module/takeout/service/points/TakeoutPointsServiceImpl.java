package cn.iocoder.yudao.module.takeout.service.points;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.member.api.point.MemberPointApi;
import cn.iocoder.yudao.module.member.api.user.MemberUserApi;
import cn.iocoder.yudao.module.member.api.user.dto.MemberUserRespDTO;
import cn.iocoder.yudao.module.member.enums.point.MemberPointBizTypeEnum;
import cn.iocoder.yudao.module.takeout.controller.app.points.vo.AppPointsLogPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.points.vo.AppPointsLogRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.points.vo.AppPointsSummaryRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.points.PointsLogDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.points.PointsLogMapper;
import cn.iocoder.yudao.module.takeout.framework.order.config.TakeoutOrderProperties;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.POINTS_NOT_ENOUGH;

@Service
@Validated
@Slf4j
public class TakeoutPointsServiceImpl implements TakeoutPointsService {

    private static final Integer TYPE_EARN = 1;
    private static final Integer TYPE_USE = 2;
    private static final String SOURCE_ORDER_COMPLETE = "订单完成赠送";
    private static final String SOURCE_ORDER_USE = "订单积分抵扣";
    private static final String SOURCE_ORDER_CANCEL = "订单取消退还积分";
    /** 外卖固定：100 积分 = 1 元 = 100 分 → 每积分抵扣 1 分 */
    public static final int TAKEOUT_POINT_UNIT_PRICE_FEN = 1;
    /** 100 积分 = 1 元 */
    public static final int POINTS_PER_YUAN = 100;
    /** useScene：0=快餐抵扣 */
    public static final int USE_SCENE_MEAL_DEDUCT = 0;

    @Resource
    private PointsLogMapper pointsLogMapper;
    @Resource
    private MemberUserApi memberUserApi;
    @Resource
    private MemberPointApi memberPointApi;
    @Resource
    private TakeoutOrderProperties takeoutOrderProperties;

    @Override
    public AppPointsSummaryRespVO getSummary(Long userId) {
        MemberUserRespDTO user = memberUserApi.getUser(userId).getCheckedData();
        AppPointsSummaryRespVO summary = new AppPointsSummaryRespVO();
        int balance = user != null && user.getPoint() != null ? user.getPoint() : 0;
        summary.setBalance(balance);
        summary.setValidTotal(balance);
        summary.setEarnedTotal(pointsLogMapper.selectSumByUserAndType(userId, TYPE_EARN));
        summary.setUsedTotal(pointsLogMapper.selectSumByUserAndType(userId, TYPE_USE));
        return summary;
    }

    @Override
    public PageResult<AppPointsLogRespVO> getLogPage(Long userId, AppPointsLogPageReqVO pageReqVO) {
        PageResult<PointsLogDO> page = pointsLogMapper.selectPageByUser(userId, pageReqVO);
        int validTotal = getSummary(userId).getValidTotal();
        java.util.List<AppPointsLogRespVO> list = page.getList().stream()
                .map(row -> buildLogResp(row, validTotal))
                .toList();
        return new PageResult<>(list, page.getTotal());
    }

    private AppPointsLogRespVO buildLogResp(PointsLogDO row, int validTotal) {
        AppPointsLogRespVO vo = BeanUtils.toBean(row, AppPointsLogRespVO.class);
        vo.setValidTotal(validTotal);
        if (TYPE_EARN.equals(row.getType())) {
            vo.setEarnDate(row.getCreateTime());
            vo.setPointsAmount(row.getPoints());
            vo.setEarnMethod(row.getSource());
        } else if (TYPE_USE.equals(row.getType())) {
            vo.setUseScene(USE_SCENE_MEAL_DEDUCT);
            vo.setUseSceneName("快餐抵扣");
            vo.setPointsConsume(row.getPoints());
            vo.setConsumeDate(row.getCreateTime());
            int pts = row.getPoints() != null ? row.getPoints() : 0;
            vo.setDeductAmount(pts / (double) POINTS_PER_YUAN);
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addPoints(Long userId, Integer points, String source, Long relatedOrderId, String bizId) {
        if (points == null || points <= 0) {
            return;
        }
        memberPointApi.addPoint(userId, points, MemberPointBizTypeEnum.ADMIN.getType(), bizId).getCheckedData();
        insertLog(userId, TYPE_EARN, points, source, relatedOrderId);
    }

    @Override
    public PointsDeductCalcResult calcDeductAmount(Long userId, int orderAmountAfterCoupon, Integer requestUsePoints) {
        if (requestUsePoints == null || requestUsePoints <= 0 || orderAmountAfterCoupon <= 0) {
            return PointsDeductCalcResult.empty();
        }
        // 外卖产品规则：积分抵扣始终开启，100 积分 = 1 元
        int unitPrice = TAKEOUT_POINT_UNIT_PRICE_FEN;
        int maxDeduct = orderAmountAfterCoupon;

        MemberUserRespDTO user = memberUserApi.getUser(userId).getCheckedData();
        int balance = user != null && user.getPoint() != null ? user.getPoint() : 0;
        if (balance <= 0) {
            return PointsDeductCalcResult.empty();
        }

        int usePoints = Math.min(requestUsePoints, balance);
        int deductAmount = usePoints * unitPrice;
        deductAmount = Math.min(deductAmount, orderAmountAfterCoupon);
        deductAmount = Math.min(deductAmount, maxDeduct);
        usePoints = deductAmount / unitPrice;
        if (usePoints <= 0) {
            return PointsDeductCalcResult.empty();
        }
        return new PointsDeductCalcResult(usePoints, usePoints * unitPrice);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void usePoints(Long userId, Integer points, Long orderId) {
        if (points == null || points <= 0) {
            return;
        }
        MemberUserRespDTO user = memberUserApi.getUser(userId).getCheckedData();
        int balance = user != null && user.getPoint() != null ? user.getPoint() : 0;
        if (balance < points) {
            throw exception(POINTS_NOT_ENOUGH);
        }
        memberPointApi.reducePoint(userId, points, MemberPointBizTypeEnum.ORDER_USE.getType(),
                String.valueOf(orderId)).getCheckedData();
        insertLog(userId, TYPE_USE, points, SOURCE_ORDER_USE, orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restorePointsOnCancel(Long userId, Long orderId) {
        PointsLogDO usedLog = pointsLogMapper.selectByOrderIdAndSource(orderId, SOURCE_ORDER_USE);
        if (usedLog == null || usedLog.getPoints() == null || usedLog.getPoints() <= 0) {
            return;
        }
        memberPointApi.addPoint(userId, usedLog.getPoints(), MemberPointBizTypeEnum.ORDER_USE_CANCEL.getType(),
                String.valueOf(orderId)).getCheckedData();
        insertLog(userId, TYPE_EARN, usedLog.getPoints(), SOURCE_ORDER_CANCEL, orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void grantOrderCompletePoints(OrderDO order) {
        if (order == null || order.getTotalAmount() == null || order.getTotalAmount() <= 0) {
            return;
        }
        if (pointsLogMapper.selectByOrderIdAndSource(order.getId(), SOURCE_ORDER_COMPLETE) != null) {
            return;
        }
        // 每满 N 元（默认 10）赠 1 积分；不使用会员全局「每元赠分」以免变回每元 1 分
        int everyYuan = takeoutOrderProperties.getPointGiveEveryYuan() != null
                && takeoutOrderProperties.getPointGiveEveryYuan() > 0
                ? takeoutOrderProperties.getPointGiveEveryYuan() : 10;
        int points = order.getTotalAmount() / (everyYuan * 100);
        if (points <= 0) {
            return;
        }
        memberPointApi.addPoint(order.getUserId(), points, MemberPointBizTypeEnum.ORDER_GIVE.getType(),
                String.valueOf(order.getId())).getCheckedData();
        insertLog(order.getUserId(), TYPE_EARN, points, SOURCE_ORDER_COMPLETE, order.getId());
    }

    private void insertLog(Long userId, Integer type, Integer points, String source, Long relatedOrderId) {
        MemberUserRespDTO user = memberUserApi.getUser(userId).getCheckedData();
        PointsLogDO log = PointsLogDO.builder()
                .userId(userId)
                .type(type)
                .points(points)
                .source(source)
                .relatedOrderId(relatedOrderId)
                .balance(user != null && user.getPoint() != null ? user.getPoint() : 0)
                .build();
        pointsLogMapper.insert(log);
    }

}
