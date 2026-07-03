package cn.iocoder.yudao.module.takeout.controller.app.staff.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "用户 App - 出餐票据（按套餐/菜系排序）")
@Data
public class AppStaffMealTicketRespVO {

    private Long orderId;
    private String orderNo;
    private String pickupCode;
    private String pickupAddress;
    private Long merchantCuisineId;
    private String cuisineName;
    private Integer cuisineSort;
    private List<Item> items;

    @Data
    public static class Item {
        private String dishName;
        private String specification;
        private Integer quantity;
    }

}
