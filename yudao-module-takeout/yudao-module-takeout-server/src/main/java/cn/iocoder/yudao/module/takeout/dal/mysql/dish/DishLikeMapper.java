package cn.iocoder.yudao.module.takeout.dal.mysql.dish;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishLikeDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

/**
 * 外卖菜品点赞记录 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface DishLikeMapper extends BaseMapperX<DishLikeDO> {

    /**
     * 根据菜品ID和用户ID查询点赞记录
     *
     * @param dishId 菜品ID
     * @param userId 用户ID
     * @return 点赞记录
     */
    default DishLikeDO selectByDishIdAndUserId(Long dishId, Long userId) {
        return selectOne("dish_id", dishId, "user_id", userId);
    }

    /**
     * 统计菜品的点赞数量
     *
     * @param dishId   菜品ID
     * @param likeType 点赞类型（1点赞/2踩）
     * @return 点赞数量
     */
    @Select("SELECT COUNT(*) FROM takeout_dish_like WHERE dish_id = #{dishId} AND like_type = #{likeType} AND deleted = 0")
    Long countByDishIdAndLikeType(Long dishId, Integer likeType);

    /**
     * 计算菜品的平均评分
     *
     * @param dishId 菜品ID
     * @return 平均评分
     */
    @Select("SELECT AVG(rating) FROM takeout_dish_like WHERE dish_id = #{dishId} AND rating IS NOT NULL AND deleted = 0")
    BigDecimal calculateAverageRating(Long dishId);
}
