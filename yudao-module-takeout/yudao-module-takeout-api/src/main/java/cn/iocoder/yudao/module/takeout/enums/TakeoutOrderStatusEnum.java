package cn.iocoder.yudao.module.takeout.enums;

import cn.hutool.core.util.ArrayUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 外卖订单状态
 * <p>
 * 流程：待支付 → 待出餐 → 配送中 → 已送达 → 已完成
 */
@Getter
@AllArgsConstructor
public enum TakeoutOrderStatusEnum implements ArrayValuable<Integer> {

    PENDING_PAYMENT(0, "待支付"),
    WAITING_PREP(1, "待出餐"),
    DELIVERING(2, "配送中"),
    DELIVERED(3, "已送达"),
    COMPLETED(4, "已完成"),
    CANCELED(5, "已取消"),
    ;

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(TakeoutOrderStatusEnum::getStatus).toArray(Integer[]::new);

    private final Integer status;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static TakeoutOrderStatusEnum valueOfStatus(Integer status) {
        return ArrayUtil.firstMatch(o -> o.getStatus().equals(status), values());
    }

    public static String getName(Integer status) {
        TakeoutOrderStatusEnum e = valueOfStatus(status);
        return e != null ? e.getName() : "未知";
    }

}
