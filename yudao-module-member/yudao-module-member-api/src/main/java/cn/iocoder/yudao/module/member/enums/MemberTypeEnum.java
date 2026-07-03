package cn.iocoder.yudao.module.member.enums;

import cn.hutool.core.util.ArrayUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 会员岗位类型（餐饮外卖小程序）
 * <p>
 * 0 店主、1 配送员、3 顾客（注册默认）
 */
@Getter
@AllArgsConstructor
public enum MemberTypeEnum implements ArrayValuable<Integer> {

    OWNER(0, "店主"),
    COURIER(1, "配送员"),
    CUSTOMER(3, "顾客"),
    ;

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(MemberTypeEnum::getType).toArray(Integer[]::new);

  /** 注册默认顾客 */
    public static final int DEFAULT_TYPE = CUSTOMER.getType();

    private final Integer type;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static MemberTypeEnum valueOfType(Integer type) {
        return ArrayUtil.firstMatch(o -> o.getType().equals(type), values());
    }

    public static boolean isOwner(Integer type) {
        return OWNER.getType().equals(type);
    }

    public static boolean isCourier(Integer type) {
        return COURIER.getType().equals(type);
    }

    public static boolean isStaff(Integer type) {
        return isOwner(type) || isCourier(type);
    }

}
