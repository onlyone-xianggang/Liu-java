package cn.iocoder.yudao.module.takeout.controller.app.staff.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "用户 App - 采购分量统计")
@Data
public class AppStaffProcurementStatRespVO {

    private List<DishStat> dishStats;
    private List<MaterialStat> materialSummary;

    @Data
    public static class DishStat {
        private Long dishId;
        private String dishName;
        private Long merchantCuisineId;
        private String cuisineName;
        private Integer totalQuantity;
        private Integer totalMaterialGram;
    }

    @Data
    public static class MaterialStat {
        private String dishName;
        private String specification;
        private Integer quantity;
        private Integer materialGram;
    }

}
