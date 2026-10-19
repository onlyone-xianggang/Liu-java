package cn.iocoder.yudao.module.takeout.dal.dataobject.lottery;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 奖品配置 DTO
 *
 * @author 芋道源码
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrizeConfigDTO {

    /**
     * 前端转盘奖项 ID（顺序固定：1/2/3/8/0/4/7/6/5）
     */
    private Integer prizeId;

    /**
     * 奖品类型（COUPON优惠券/POINTS积分/CASH现金券/GIFT礼品/AGAIN再来一次/START开始位/NONE谢谢参与）
     */
    private String prizeType;

    /**
     * 奖品名称
     */
    private String prizeName;

    /**
     * 奖品价值（分或积分数）
     */
    private Integer prizeValue;

    /**
     * 中奖概率（千分比，如：100表示10%）
     */
    private Integer probability;

    /**
     * 奖品库存（-1表示无限）
     */
    private Integer stock;

    /**
     * 奖品图标URL
     */
    private String prizeIcon;

    /**
     * 奖品描述
     */
    private String description;

    /**
     * 关联优惠券模板 ID（COUPON 类型时使用）
     */
    private Long couponTemplateId;

    /**
     * 是否启用（0禁用/1启用）
     */
    private Integer status;

}
