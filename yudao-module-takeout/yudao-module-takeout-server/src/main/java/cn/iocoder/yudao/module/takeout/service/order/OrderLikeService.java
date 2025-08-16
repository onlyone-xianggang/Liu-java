package cn.iocoder.yudao.module.takeout.service.order;

import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderLikeDO;

import java.math.BigDecimal;

/**
 * 外卖订单点赞 Service 接口
 *
 * @author 芋道源码
 */
public interface OrderLikeService {

    /**
     * 订单点赞/踩
     *
     * @param orderId    订单ID
     * @param userId     用户ID
     * @param likeType   操作类型（1点赞/2踩）
     * @param rating     评分（可选）
     * @param comment    评价内容（可选）
     * @return 是否成功
     */
    boolean likeOrder(Long orderId, Long userId, Integer likeType, BigDecimal rating, String comment);

    /**
     * 取消点赞/踩
     *
     * @param orderId 订单ID
     * @param userId  用户ID
     * @return 是否成功
     */
    boolean unlikeOrder(Long orderId, Long userId);

    /**
     * 获取用户对订单的点赞状态
     *
     * @param orderId 订单ID
     * @param userId  用户ID
     * @return 点赞记录，null表示未操作
     */
    OrderLikeDO getUserOrderLikeStatus(Long orderId, Long userId);

    /**
     * 检查用户是否已对订单点赞
     *
     * @param orderId 订单ID
     * @param userId  用户ID
     * @return 是否已点赞
     */
    boolean hasUserLikedOrder(Long orderId, Long userId);

    /**
     * 统计订单的点赞数量
     *
     * @param orderId  订单ID
     * @param likeType 点赞类型（1点赞/2踩）
     * @return 点赞数量
     */
    Long countOrderLikes(Long orderId, Integer likeType);

    /**
     * 更新订单的统计数据
     *
     * @param orderId 订单ID
     */
    void updateOrderStatistics(Long orderId);
}
