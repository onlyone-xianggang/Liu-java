package cn.iocoder.yudao.module.takeout.service.order;

import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderLikeDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.order.OrderLikeMapper;
import cn.iocoder.yudao.module.takeout.dal.mysql.order.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.*;

/**
 * 外卖订单点赞 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Slf4j
public class OrderLikeServiceImpl implements OrderLikeService {

    @Resource
    private OrderLikeMapper orderLikeMapper;

    @Resource
    private OrderMapper orderMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean likeOrder(Long orderId, Long userId, Integer likeType, BigDecimal rating, String comment) {
        // 1. 校验订单是否存在且已完成
        OrderDO order = orderMapper.selectById(orderId);
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        if (!Objects.equals(order.getUserId(), userId)) {
            throw exception(ORDER_NOT_EXISTS);
        }
        if (order.getStatus() != 4) { // 只有已完成的订单可以点赞
            log.warn("订单状态不允许点赞，订单ID: {}, 状态: {}", orderId, order.getStatus());
            return false;
        }

        // 2. 检查是否已经点赞过
        OrderLikeDO existingLike = orderLikeMapper.selectByOrderIdAndUserId(orderId, userId);
        
        if (existingLike != null) {
            // 如果操作类型相同，不允许重复操作
            if (Objects.equals(existingLike.getLikeType(), likeType)) {
                log.warn("用户已对订单进行过相同操作，用户ID: {}, 订单ID: {}, 操作类型: {}", userId, orderId, likeType);
                return false;
            }
            
            // 如果操作类型不同，更新记录
            existingLike.setLikeType(likeType);
            existingLike.setRating(rating);
            existingLike.setComment(comment);
            orderLikeMapper.updateById(existingLike);
        } else {
            // 3. 创建新的点赞记录
            OrderLikeDO orderLike = OrderLikeDO.builder()
                    .orderId(orderId)
                    .userId(userId)
                    .likeType(likeType)
                    .rating(rating)
                    .comment(comment)
                    .build();
            orderLikeMapper.insert(orderLike);
        }

        // 4. 更新订单表的点赞状态和评分
        OrderDO updateOrder = new OrderDO();
        updateOrder.setId(orderId);
        updateOrder.setLikeStatus(likeType);
        updateOrder.setUserRating(rating);
        orderMapper.updateById(updateOrder);

        log.info("用户点赞订单成功，用户ID: {}, 订单ID: {}, 操作类型: {}, 评分: {}", userId, orderId, likeType, rating);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unlikeOrder(Long orderId, Long userId) {
        // 1. 查找已有的点赞记录
        OrderLikeDO existingLike = orderLikeMapper.selectByOrderIdAndUserId(orderId, userId);
        if (existingLike == null) {
            return false;
        }

        // 2. 删除点赞记录（软删除）
        orderLikeMapper.deleteById(existingLike.getId());

        // 3. 更新订单表的点赞状态
        OrderDO updateOrder = new OrderDO();
        updateOrder.setId(orderId);
        updateOrder.setLikeStatus(0); // 重置为未操作
        updateOrder.setUserRating(null); // 清除评分
        orderMapper.updateById(updateOrder);

        log.info("用户取消点赞订单成功，用户ID: {}, 订单ID: {}", userId, orderId);
        return true;
    }

    @Override
    public OrderLikeDO getUserOrderLikeStatus(Long orderId, Long userId) {
        return orderLikeMapper.selectByOrderIdAndUserId(orderId, userId);
    }

    @Override
    public boolean hasUserLikedOrder(Long orderId, Long userId) {
        OrderLikeDO orderLike = getUserOrderLikeStatus(orderId, userId);
        return orderLike != null && orderLike.getLikeType() == 1; // 1表示点赞
    }

    @Override
    public Long countOrderLikes(Long orderId, Integer likeType) {
        return orderLikeMapper.countByOrderIdAndLikeType(orderId, likeType);
    }

    @Override
    public void updateOrderStatistics(Long orderId) {
        // 这个方法可以用于批量更新订单统计数据
        // 目前订单的点赞状态是基于单个用户的，暂时不需要实现
        log.debug("更新订单统计数据，订单ID: {}", orderId);
    }
}
