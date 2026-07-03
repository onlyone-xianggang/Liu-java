package cn.iocoder.yudao.module.takeout.controller.app.apply.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "用户 App - 餐损赔付申请")
@Data
public class AppOrderDamageClaimCreateReqVO {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotBlank(message = "餐损说明不能为空")
    private String description;

    private List<String> imageUrls;

    @NotNull(message = "申请金额不能为空")
    @Min(value = 1, message = "申请金额必须大于 0")
    private Integer claimAmount;

}
