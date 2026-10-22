package cn.iocoder.yudao.module.takeout.util;

import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishDO;

/**
 * 菜品单价解析（购物车 list / 结算 calculate-pay / 下单共用，避免口径漂移）。
 * <p>
 * 规则与历史 {@code AppTakeoutCartController#resolvePrice} 一致：
 * 空规格优先一格价；各档位缺价时回退到其它正价格。
 */
public final class DishPriceUtils {

    private DishPriceUtils() {
    }

    /**
     * @param specification 规格：frame / small / standard / beverage / 空
     * @return 单价（分），无有效价时 0
     */
    public static int resolveUnitPrice(DishDO dish, String specification) {
        if (dish == null) {
            return 0;
        }
        // 饮品
        if (dish.getProductType() != null && dish.getProductType() == 2) {
            return firstPositive(dish.getFramePrice(), dish.getUnitPrice(), dish.getBeveragePrice());
        }
        String spec = specification == null ? "" : specification.trim();
        if ("small".equals(spec)) {
            return firstPositive(dish.getSmallPortionPrice(), dish.getFramePrice(), dish.getStandardPrice());
        }
        if ("standard".equals(spec)) {
            return firstPositive(dish.getStandardPrice(), dish.getFramePrice(), dish.getSmallPortionPrice());
        }
        if ("frame".equals(spec) || "beverage".equals(spec) || spec.isEmpty()) {
            return firstPositive(dish.getFramePrice(), dish.getStandardPrice(), dish.getSmallPortionPrice());
        }
        // 未知规格：与空规格相同，优先一格
        return firstPositive(dish.getFramePrice(), dish.getStandardPrice(), dish.getSmallPortionPrice());
    }

    /** 取第一个大于 0 的价格；都没有则返回 0 */
    public static int firstPositive(Integer... prices) {
        if (prices == null) {
            return 0;
        }
        for (Integer price : prices) {
            if (price != null && price > 0) {
                return price;
            }
        }
        return 0;
    }

}
