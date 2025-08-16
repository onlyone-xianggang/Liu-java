package cn.iocoder.yudao.module.takeout.controller.app.dish.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Schema(description = "用户 App - 菜品点赞请求 VO")
@Data
public class AppDishLikeReqVO {

    @Schema(description = "菜品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "菜品ID不能为空")
    private Long dishId;

    @Schema(description = "操作类型（1点赞/2踩）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "操作类型不能为空")
    private Integer likeType;

    @Schema(description = "评分（1.0-5.0分）", example = "4.5")
    @DecimalMin(value = "1.0", message = "评分不能低于1.0分")
    @DecimalMax(value = "5.0", message = "评分不能超过5.0分")
    private BigDecimal rating;

    @Schema(description = "评价内容", example = "非常美味，强烈推荐！")
    private String comment;
}
