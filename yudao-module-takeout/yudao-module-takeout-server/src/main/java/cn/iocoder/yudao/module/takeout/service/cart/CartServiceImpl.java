package cn.iocoder.yudao.module.takeout.service.cart;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.dal.dataobject.cart.CartDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lunchbox.LunchBoxDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.cart.CartMapper;
import cn.iocoder.yudao.module.takeout.service.dish.DishService;
import cn.iocoder.yudao.module.takeout.service.lunchbox.LunchBoxService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.*;

@Service
@Validated
public class CartServiceImpl implements CartService {

    @Resource
    private CartMapper cartMapper;
    @Resource
    private DishService dishService;
    @Resource
    private LunchBoxService lunchBoxService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addCart(Long userId, Long merchantId, Long lunchBoxId, Long dishId, Integer quantity, String specification) {
        LunchBoxDO lunchBox = lunchBoxService.validateEnabledLunchBox(merchantId, lunchBoxId);
        DishDO dish = dishService.getDish(dishId);
        if (dish == null || dish.getStatus() == null || dish.getStatus() != 1) {
            throw exception(DISH_NOT_EXISTS);
        }
        if (!merchantId.equals(dish.getMerchantId())) {
            throw exception(DISH_NOT_EXISTS);
        }
        if (dish.getLunchBoxId() == null || !lunchBox.getId().equals(dish.getLunchBoxId())) {
            throw exception(DISH_LUNCH_BOX_MISMATCH);
        }

        // 切换餐盒：清空该用户购物车后再加购
        List<CartDO> existingCart = cartMapper.selectListByUserId(userId);
        boolean needClear = existingCart.stream().anyMatch(item ->
                item.getLunchBoxId() != null && !lunchBoxId.equals(item.getLunchBoxId()));
        if (needClear) {
            cartMapper.physicalDeleteByUserId(userId);
        }

        String spec = normalizeSpec(specification);
        CartDO existing = cartMapper.selectByUserAndDishSpec(userId, merchantId, dishId, spec);
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
            existing.setSelected(1);
            existing.setLunchBoxId(lunchBoxId);
            cartMapper.updateById(existing);
            return existing.getId();
        }
        CartDO cart = CartDO.builder()
                .userId(userId)
                .merchantId(merchantId)
                .lunchBoxId(lunchBoxId)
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
