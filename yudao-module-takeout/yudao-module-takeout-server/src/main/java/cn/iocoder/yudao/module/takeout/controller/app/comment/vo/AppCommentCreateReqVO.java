package cn.iocoder.yudao.module.takeout.controller.app.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "用户 App - 创建评价 Request VO")
@Data
public class AppCommentCreateReqVO {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotNull(message = "订单明细ID不能为空")
    private Long orderItemId;

    @NotNull(message = "菜品ID不能为空")
    private Long dishId;

    @NotBlank(message = "菜品名称不能为空")
    private String dishName;

    @NotNull(message = "评分不能为空")
    @Min(1)
    @Max(5)
    private Integer rating;

    private String content;

    private List<String> images;

    private Integer isAnonymous;

}
