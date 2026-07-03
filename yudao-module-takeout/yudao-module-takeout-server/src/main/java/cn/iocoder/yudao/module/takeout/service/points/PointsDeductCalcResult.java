package cn.iocoder.yudao.module.takeout.service.points;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PointsDeductCalcResult {

    /** 实际使用积分数 */
    private Integer usePoints;
    /** 积分抵扣金额（分） */
    private Integer deductAmount;

    public static PointsDeductCalcResult empty() {
        return new PointsDeductCalcResult(0, 0);
    }

}
