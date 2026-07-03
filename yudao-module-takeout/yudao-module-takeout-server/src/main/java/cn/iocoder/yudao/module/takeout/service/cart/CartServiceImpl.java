package cn.iocoder.yudao.module.takeout.service.cart;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.dal.dataobject.cart.CartDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.cart.CartMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.CART_NOT_EXISTS;

@Service
@Validated
public class CartServiceImpl implements CartService {

    @Resource
    private CartMapper cartMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addCart(Long userId, Long merchantId, Long dishId, Integer quantity, String specification) {
        String spec = normalizeSpec(specification);
        CartDO existing = cartMapper.selectByUserAndDishSpec(userId, merchantId, dishId, spec);
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
            existing.setSelected(1);
            cartMapper.updateById(existing);
            return existing.getId();
        }
        CartDO cart = CartDO.builder()
                .userId(userId)
                .merchantId(merchantId)
                .dishId(dishId)
                .quantity(quantity)
                .specification(spec)
                .selected(1)
                .build();
        cartMapper.insert(cart);
        return cart.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCartQuantity(Long userId, Long id, Integer quantity) {
        CartDO cart = validateCartExists(userId, id);
        if (quantity <= 0) {
            cartMapper.physicalDeleteByUserAndIds(userId, List.of(id));
            return;
        }
        cart.setQuantity(quantity);
        cartMapper.updateById(cart);
    }

    @Override
    public void updateCartSelected(Long userId, List<Long> ids, Boolean selected) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        List<CartDO> carts = cartMapper.selectList(new LambdaQueryWrapperX<CartDO>()
                .eq(CartDO::getUserId, userId)
                .in(CartDO::getId, ids));
        for (CartDO cart : carts) {
            cart.setSelected(Boolean.TRUE.equals(selected) ? 1 : 0);
            cartMapper.updateById(cart);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCart(Long userId, List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        cartMapper.physicalDeleteByUserAndIds(userId, ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearCart(Long userId) {
        cartMapper.physicalDeleteByUserId(userId);
    }

    @Override
    public List<CartDO> getCartList(Long userId) {
        return cartMapper.selectListByUserId(userId);
    }

    @Override
    public Integer getCartCount(Long userId) {
        return getCartList(userId).stream().mapToInt(CartDO::getQuantity).sum();
    }

    @Override
    public CartDO getCart(Long userId, Long id) {
        return validateCartExists(userId, id);
    }

    private CartDO validateCartExists(Long userId, Long id) {
        CartDO cart = cartMapper.selectById(id);
        if (cart == null || !userId.equals(cart.getUserId())) {
            throw exception(CART_NOT_EXISTS);
        }
        return cart;
    }

    private String normalizeSpec(String specification) {
        return specification == null ? "" : specification.trim();
    }

}
