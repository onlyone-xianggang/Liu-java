package cn.iocoder.yudao.module.takeout.controller.app.staff.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Schema(description = "用户 App - 员工订单 Response VO")
@Data
public class AppStaffOrderRespVO {

    private Long id;
    private String orderNo;
    private Long userId;
    private String pickupCode;
    private Integer status;
    private String statusName;
    private LocalDate expectedDate;
    private Integer mealType;
    private String mealTypeName;
    private Long deliveryPointId;
    private String deliveryPointName;
    private String pickupAddress;
    private Integer totalAmount;
    private String notes;

}
