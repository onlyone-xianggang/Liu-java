package cn.iocoder.yudao.module.takeout.service.lottery;

import cn.iocoder.yudao.module.takeout.controller.app.lottery.vo.AppLotteryConfigRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.PrizeConfigDTO;

import java.util.ArrayList;
import java.util.List;

/**
 * 内置转盘奖项（顺序固定，与前端一致）与规则说明。
 * 概率单位：千分比（0.5% = 5）。
 */
public final class LotteryBuiltinPrizes {

    public static final int PRIZE_START = 0;
    public static final int PRIZE_CASH_12 = 1;
    public static final int PRIZE_DISCOUNT_95 = 2;
    public static final int PRIZE_DISCOUNT_90 = 3;
    public static final int PRIZE_GIFT = 4;
    public static final int PRIZE_THANKS = 5;
    public static final int PRIZE_AGAIN = 6;
    public static final int PRIZE_POINT_1 = 7;
    public static final int PRIZE_DISCOUNT_85 = 8;

    /** 12 元现金券基础日配额 */
    public static final int CASH_BASE_QUOTA = 1;
    /** 前一天每满 N 单，现金券配额 +1 */
    public static final int CASH_ORDERS_PER_EXTRA = 50;

    private LotteryBuiltinPrizes() {
    }

    /**
     * 转盘展示顺序（必须与前端一致）
     */
    public static List<PrizeConfigDTO> defaultPrizeConfigs() {
        List<PrizeConfigDTO> list = new ArrayList<>();
        list.add(prize(PRIZE_CASH_12, "12元现金卷", "CASH", 1200, 5, -1));
        list.add(prize(PRIZE_DISCOUNT_95, "9.5折卷", "COUPON", 95, 60, -1));
        list.add(prize(PRIZE_DISCOUNT_90, "9折卷", "COUPON", 90, 40, -1));
        list.add(prize(PRIZE_DISCOUNT_85, "8.5折卷", "COUPON", 85, 20, -1));
        list.add(prize(PRIZE_START, "开始", "START", 0, 0, -1));
        list.add(prize(PRIZE_GIFT, "随机小礼品", "GIFT", 0, 50, -1));
        list.add(prize(PRIZE_POINT_1, "1积分", "POINTS", 1, 300, -1));
        list.add(prize(PRIZE_AGAIN, "再来一次", "AGAIN", 0, 50, -1));
        list.add(prize(PRIZE_THANKS, "谢谢参与", "NONE", 0, 475, -1));
        return list;
    }

    public static List<AppLotteryConfigRespVO.LotteryRule> defaultRules() {
        List<AppLotteryConfigRespVO.LotteryRule> rules = new ArrayList<>();
        rules.add(rule(0, "本奖项属于免费参与，积分不可提现、不可交易、不可转赠; "));
        rules.add(rule(1, "每人每天一次免费抽奖机会，于每日凌晨刷新，使用完后可观看完整广告获取1抽奖机会，每日广告观看上限10次;"));
        rules.add(rule(2, "奖品以卡卷的形式发放至个人卡卷包，下单时可选择使用对应的卡卷;"));
        rules.add(rule(3, "现金卷有效期为1天（24小时），过期自动作废，作废24小时后消失；"));
        rules.add(rule(4, "卡卷有效期均为3天（72小时），过期自动作废，作废24小时后消失;"));
        rules.add(rule(5, "积分有效期为永久，每满100分可在订餐时抵扣1元餐费；"));
        rules.add(rule(6, "订餐时若选择随机小礼品卡片，则随餐送出的可能为水果、矿泉水、饮品等等，礼品数量不一；"));
        rules.add(rule(7, " 最终解释权归主办方所有;"));
        return rules;
    }

    public static List<PrizeConfigDTO> drawablePrizes(List<PrizeConfigDTO> all) {
        List<PrizeConfigDTO> result = new ArrayList<>();
        for (PrizeConfigDTO p : all) {
            if (p == null || p.getPrizeId() == null) {
                continue;
            }
            if (p.getPrizeId() == PRIZE_START) {
                continue;
            }
            if (p.getStatus() != null && p.getStatus() == 0) {
                continue;
            }
            if (p.getProbability() == null || p.getProbability() <= 0) {
                continue;
            }
            result.add(p);
        }
        return result;
    }

    private static PrizeConfigDTO prize(int id, String name, String type, int value, int probability, int stock) {
        return PrizeConfigDTO.builder()
                .prizeId(id)
                .prizeName(name)
                .prizeType(type)
                .prizeValue(value)
                .probability(probability)
                .stock(stock)
                .status(1)
                .build();
    }

    private static AppLotteryConfigRespVO.LotteryRule rule(int id, String text) {
        return AppLotteryConfigRespVO.LotteryRule.builder().id(id).text(text).build();
    }

}
