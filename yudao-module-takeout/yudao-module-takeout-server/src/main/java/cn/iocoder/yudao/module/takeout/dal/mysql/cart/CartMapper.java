package cn.iocoder.yudao.module.takeout.dal.mysql.cart;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.dal.dataobject.cart.CartDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

@Mapper
public interface CartMapper extends BaseMapperX<CartDO> {

    default List<CartDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<CartDO>()
                .eq(CartDO::getUserId, userId)
                .orderByDesc(CartDO::getId));
    }

    default CartDO selectByUserAndDishSpec(Long userId, Long merchantId, Long dishId, String specification) {
        return selectOne(new LambdaQueryWrapperX<CartDO>()
                .eq(CartDO::getUserId, userId)
                .eq(CartDO::getMerchantId, merchantId)
                .eq(CartDO::getDishId, dishId)
                .eq(CartDO::getSpecification, specification));
    }

    /**
     * 购物车为临时数据，删除时使用物理删除，避免软删与 uniq 唯一键冲突
     */
    @Delete("""
            <script>
            DELETE FROM takeout_cart
            WHERE user_id = #{userId}
              AND id IN
              <foreach collection="ids" item="id" open="(" separator="," close=")">#{id}</foreach>
            </script>
            """)
    void physicalDeleteByUserAndIds(@Param("userId") Long userId, @Param("ids") Collection<Long> ids);

    @Delete("DELETE FROM takeout_cart WHERE user_id = #{userId}")
    void physicalDeleteByUserId(@Param("userId") Long userId);

}
