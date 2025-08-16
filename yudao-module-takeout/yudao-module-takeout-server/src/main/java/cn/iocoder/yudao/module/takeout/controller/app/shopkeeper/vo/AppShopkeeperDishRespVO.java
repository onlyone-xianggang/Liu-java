package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 店主菜品信息 Response VO
 *
 * @author 芋道源码
 */
@Schema(description = "用户 App - 店主菜品信息 Response VO")
@Data
public class AppShopkeeperDishRespVO {

    @Schema(description = "菜品ID", example = "1")
    private Long id;

    @Schema(description = "商家ID", example = "1")
    private Long merchantId;

    @Schema(description = "菜品名称", example = "宫保鸡丁")
    private String name;

    @Schema(description = "菜品分类ID", example = "1")
    private Long categoryId;

    @Schema(description = "菜品分类名称", example = "热菜")
    private String categoryName;

    @Schema(description = "菜品描述", example = "经典川菜，香辣可口")
    private String description;

    @Schema(description = "菜品图片URL", example = "https://example.com/dish.jpg")
    private String imageUrl;

    @Schema(description = "菜品价格", example = "28.00")
    private BigDecimal price;

    @Schema(description = "菜品原价", example = "35.00")
    private BigDecimal originalPrice;

    @Schema(description = "菜品状态（1上架/0下架）", example = "1")
    private Integer status;

    @Schema(description = "是否推荐", example = "false")
    private Boolean recommended;

    @Schema(description = "库存数量", example = "100")
    private Integer stock;

    @Schema(description = "排序", example = "1")
    private Integer sort;

    @Schema(description = "营养信息", example = "热量：250卡路里")
    private String nutritionInfo;

    @Schema(description = "过敏信息", example = "含有花生")
    private String allergyInfo;

    @Schema(description = "点赞数量", example = "10")
    private Integer likeCount;

    @Schema(description = "踩数量", example = "2")
    private Integer dislikeCount;

    @Schema(description = "平均评分", example = "4.5")
    private BigDecimal averageRating;

    @Schema(description = "销量", example = "150")
    private Integer salesCount;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
