package cn.iocoder.yudao.module.takeout.service.dish;

import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishLikeDO;

import java.math.BigDecimal;

/**
 * 外卖菜品点赞 Service 接口
 *
 * @author 芋道源码
 */
public interface DishLikeService {

    /**
     * 菜品点赞/踩
     *
     * @param dishId     菜品ID
     * @param userId     用户ID
     * @param likeType   操作类型（1点赞/2踩）
     * @param rating     评分（可选）
     * @param comment    评价内容（可选）
     * @return 是否成功
     */
    boolean likeDish(Long dishId, Long userId, Integer likeType, BigDecimal rating, String comment);

    /**
     * 取消点赞/踩
     *
     * @param dishId 菜品ID
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean unlikeDish(Long dishId, Long userId);

    /**
     * 获取用户对菜品的点赞状态
     *
     * @param dishId 菜品ID
     * @param userId 用户ID
     * @return 点赞记录，null表示未操作
     */
    DishLikeDO getUserDishLikeStatus(Long dishId, Long userId);

    /**
     * 检查用户是否已对菜品点赞
     *
     * @param dishId 菜品ID
     * @param userId 用户ID
     * @return 是否已点赞
     */
    boolean hasUserLikedDish(Long dishId, Long userId);

    /**
     * 统计菜品的点赞数量
     *
     * @param dishId   菜品ID
     * @param likeType 点赞类型（1点赞/2踩）
     * @return 点赞数量
     */
    Long countDishLikes(Long dishId, Integer likeType);

    /**
     * 更新菜品的统计数据（点赞数、踩数、平均评分）
     *
     * @param dishId 菜品ID
     */
    void updateDishStatistics(Long dishId);

    /**
     * 计算菜品的平均评分
     *
     * @param dishId 菜品ID
     * @return 平均评分
     */
    BigDecimal calculateAverageRating(Long dishId);
}
