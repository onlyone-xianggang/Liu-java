package cn.iocoder.yudao.module.takeout.dal.mysql.order;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderLikeDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 外卖订单点赞记录 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface OrderLikeMapper extends BaseMapperX<OrderLikeDO> {

    /**
     * 根据订单ID和用户ID查询点赞记录
     *
     * @param orderId 订单ID
     * @param userId  用户ID
     * @return 点赞记录
     */
    default OrderLikeDO selectByOrderIdAndUserId(Long orderId, Long userId) {
        return selectOne("order_id", orderId, "user_id", userId);
    }

    /**
     * 统计订单的点赞数量
     *
     * @param orderId  订单ID
     * @param likeType 点赞类型（1点赞/2踩）
     * @return 点赞数量
     */
    @Select("SELECT COUNT(*) FROM takeout_order_like WHERE order_id = #{orderId} AND like_type = #{likeType} AND deleted = 0")
    Long countByOrderIdAndLikeType(Long orderId, Integer likeType);
}
