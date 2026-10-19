package cn.iocoder.yudao.module.takeout.service.beverage;

import cn.iocoder.yudao.module.takeout.controller.app.category.vo.AppBeverageOptionRespVO;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 店主选饮品时的内置品牌/规格字典（不走数据库）。
 */
public final class BuiltinBeverageCatalog {

    private static final List<AppBeverageOptionRespVO> OPTIONS = List.of(
            option(0, "可口可乐", "300ml 迷你瓶", "330ml 矮罐", "330ml 高细罐", "600ml", "1.25L", "2L*6"),
            option(1, "零度可乐", "330ml"),
            option(2, "百事可乐", "300ml 迷你瓶", "330ml 矮罐", "600ml"),
            option(3, "雪碧", "300ml 迷你瓶", "330ml 矮罐", "330ml 高细罐", "600ml", "1.25L", "2L"),
            option(4, "芬达", "300ml 迷你瓶", "330ml 矮罐", "330ml 高细罐", "600ml", "1.25L"),
            option(5, "七喜/美年达", "300ml 迷你瓶", "330ml 矮罐", "330ml 高细罐", "600ml", "1.25L"),
            option(6, "怡宝 矿泉水", "350ml", "550ml"),
            option(7, "百岁山 矿泉水", "348ml", "570ml"),
            option(8, "农夫山泉 矿泉水", "380ml", "550ml"),
            option(9, "冰露 矿泉水", "350ml", "550ml"),
            option(10, "纯悦 矿泉水", "350ml"),
            option(11, "康师傅 矿泉水", "550ml"),
            option(12, "娃哈哈 矿泉水", "596ml"),
            option(13, "康师傅 冰红茶", "250ml", "500ml"),
            option(14, "康师傅 绿茶", "500ml"),
            option(15, "康师傅 茉莉蜜茶", "250ml", "500ml"),
            option(16, "康师傅 茉莉清茶", "500ml"),
            option(17, "康师傅 酸梅汤", "500ml"),
            option(18, "统一冰红茶", "500ml"),
            option(19, "三得利乌龙茶（无糖）", "500ml"),
            option(20, "维他柠檬茶", "250ml"),
            option(21, "脉动", "600ml"),
            option(22, "尖叫", "550ml"),
            option(23, "海之言", "500ml"),
            option(24, "红牛", "250ml"),
            option(25, "王老吉/加多宝", "310ml")
    );

    private static final Map<Long, AppBeverageOptionRespVO> BY_ID = OPTIONS.stream()
            .collect(Collectors.toUnmodifiableMap(AppBeverageOptionRespVO::getId, Function.identity()));

    private BuiltinBeverageCatalog() {
    }

    public static List<AppBeverageOptionRespVO> list() {
        return OPTIONS;
    }

    public static List<String> specifications(Long id) {
        AppBeverageOptionRespVO option = BY_ID.get(id);
        return option == null ? List.of() : option.getChildren();
    }

    private static AppBeverageOptionRespVO option(long id, String label, String... children) {
        return new AppBeverageOptionRespVO(id, label, List.of(children));
    }

}
