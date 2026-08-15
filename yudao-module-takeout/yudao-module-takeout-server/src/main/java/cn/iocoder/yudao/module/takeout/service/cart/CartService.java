package cn.iocoder.yudao.module.takeout.service.cart;

import cn.iocoder.yudao.module.takeout.dal.dataobject.cart.CartDO;

import java.util.List;

public interface CartService {

    Long addCart(Long userId, Long merchantId, Long lunchBoxId, Long dishId, Integer quantity, String specification);

    void updateCartQuantity(Long userId, Long id, Integer quantity);

    void updateCartSelected(Long userId, List<Long> ids, Boolean selected);

    void deleteCart(Long userId, List<Long> ids);

    void clearCart(Long userId);

    List<CartDO> getCartList(Long userId);

    Integer getCartCount(Long userId);

    CartDO getCart(Long userId, Long id);

}
