package cn.iocoder.yudao.module.takeout.service.dish;

import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishLikeDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.dish.DishLikeMapper;
import cn.iocoder.yudao.module.takeout.dal.mysql.dish.DishMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.*;

/**
 * 外卖菜品点赞 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Slf4j
public class DishLikeServiceImpl implements DishLikeService {

    @Resource
    private DishLikeMapper dishLikeMapper;

    @Resource
    private DishMapper dishMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean likeDish(Long dishId, Long userId, Integer likeType, BigDecimal rating, String comment) {
        // 1. 校验菜品是否存在且已上架
        DishDO dish = dishMapper.selectById(dishId);
        if (dish == null) {
            throw exception(DISH_NOT_EXISTS);
        }
        if (dish.getStatus() != 1) { // 只有已上架的菜品可以点赞
            log.warn("菜品状态不允许点赞，菜品ID: {}, 状态: {}", dishId, dish.getStatus());
            return false;
        }

        // 2. 检查是否已经点赞过
        DishLikeDO existingLike = dishLikeMapper.selectByDishIdAndUserId(dishId, userId);
        
        if (existingLike != null) {
            // 如果操作类型相同，不允许重复操作
            if (Objects.equals(existingLike.getLikeType(), likeType)) {
                log.warn("用户已对菜品进行过相同操作，用户ID: {}, 菜品ID: {}, 操作类型: {}", userId, dishId, likeType);
                return false;
            }
            
            // 如果操作类型不同，更新记录
            existingLike.setLikeType(likeType);
            existingLike.setRating(rating);
            existingLike.setComment(comment);
            dishLikeMapper.updateById(existingLike);
        } else {
            // 3. 创建新的点赞记录
            DishLikeDO dishLike = DishLikeDO.builder()
                    .dishId(dishId)
                    .userId(userId)
                    .likeType(likeType)
                    .rating(rating)
                    .comment(comment)
                    .build();
            dishLikeMapper.insert(dishLike);
        }

        // 4. 更新菜品统计数据
        updateDishStatistics(dishId);

        log.info("用户点赞菜品成功，用户ID: {}, 菜品ID: {}, 操作类型: {}, 评分: {}", userId, dishId, likeType, rating);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unlikeDish(Long dishId, Long userId) {
        // 1. 查找已有的点赞记录
        DishLikeDO existingLike = dishLikeMapper.selectByDishIdAndUserId(dishId, userId);
        if (existingLike == null) {
            return false;
        }

        // 2. 删除点赞记录（软删除）
        dishLikeMapper.deleteById(existingLike.getId());

        // 3. 更新菜品统计数据
        updateDishStatistics(dishId);

        log.info("用户取消点赞菜品成功，用户ID: {}, 菜品ID: {}", userId, dishId);
        return true;
    }

    @Override
    public DishLikeDO getUserDishLikeStatus(Long dishId, Long userId) {
        return dishLikeMapper.selectByDishIdAndUserId(dishId, userId);
    }

    @Override
    public boolean hasUserLikedDish(Long dishId, Long userId) {
        DishLikeDO dishLike = getUserDishLikeStatus(dishId, userId);
        return dishLike != null && dishLike.getLikeType() == 1; // 1表示点赞
    }

    @Override
    public Long countDishLikes(Long dishId, Integer likeType) {
        return dishLikeMapper.countByDishIdAndLikeType(dishId, likeType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDishStatistics(Long dishId) {
        // 统计点赞数
        Long likeCount = countDishLikes(dishId, 1);
        
        // 统计踩数
        Long dislikeCount = countDishLikes(dishId, 2);
        
        // 计算平均评分
        BigDecimal averageRating = calculateAverageRating(dishId);
        
        // 更新菜品表
        DishDO updateDish = new DishDO();
        updateDish.setId(dishId);
        updateDish.setLikeCount(likeCount.intValue());
        updateDish.setDislikeCount(dislikeCount.intValue());
        updateDish.setAverageRating(averageRating);
        
        dishMapper.updateById(updateDish);
        
        log.debug("更新菜品统计数据，菜品ID: {}, 点赞数: {}, 踩数: {}, 平均评分: {}", 
                dishId, likeCount, dislikeCount, averageRating);
    }

    @Override
    public BigDecimal calculateAverageRating(Long dishId) {
        BigDecimal averageRating = dishLikeMapper.calculateAverageRating(dishId);
        return averageRating != null ? averageRating.setScale(2, RoundingMode.HALF_UP) : null;
    }
}
