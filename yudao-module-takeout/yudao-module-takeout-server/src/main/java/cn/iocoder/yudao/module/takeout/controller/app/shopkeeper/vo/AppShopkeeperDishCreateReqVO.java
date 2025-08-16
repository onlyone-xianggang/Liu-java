package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 店主创建菜品 Request VO
 *
 * @author 芋道源码
 */
@Schema(description = "用户 App - 店主创建菜品 Request VO")
@Data
public class AppShopkeeperDishCreateReqVO {

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "菜品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "宫保鸡丁")
    @NotBlank(message = "菜品名称不能为空")
    @Length(max = 100, message = "菜品名称长度不能超过100个字符")
    private String name;

    @Schema(description = "菜品分类ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "菜品分类不能为空")
    private Long categoryId;

    @Schema(description = "菜品描述", example = "经典川菜，香辣可口")
    @Length(max = 500, message = "菜品描述长度不能超过500个字符")
    private String description;

    @Schema(description = "菜品图片URL", example = "https://example.com/dish.jpg")
    private String imageUrl;

    @Schema(description = "菜品价格", requiredMode = Schema.RequiredMode.REQUIRED, example = "28.00")
    @NotNull(message = "菜品价格不能为空")
    @DecimalMin(value = "0.01", message = "菜品价格必须大于0")
    private BigDecimal price;

    @Schema(description = "菜品原价", example = "35.00")
    private BigDecimal originalPrice;

    @Schema(description = "菜品状态（1上架/0下架）", example = "1")
    private Integer status = 1; // 默认上架

    @Schema(description = "是否推荐（true推荐/false不推荐）", example = "false")
    private Boolean recommended = false;

    @Schema(description = "库存数量", example = "100")
    private Integer stock;

    @Schema(description = "排序", example = "1")
    private Integer sort = 0;

    @Schema(description = "营养信息", example = "热量：250卡路里")
    private String nutritionInfo;

    @Schema(description = "过敏信息", example = "含有花生")
    private String allergyInfo;
}
