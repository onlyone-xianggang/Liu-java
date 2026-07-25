package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "用户 App - 店主每日食材 Response VO")
@Data
public class AppShopkeeperIngredientRespVO {

    @Schema(description = "食材展示ID")
    private Long id;

    @Schema(description = "商家ID")
    private Long merchantId;

    @Schema(description = "图片URL")
    private String imageUrl;

    @Schema(description = "文字说明")
    private String description;

    @Schema(description = "拍摄日期")
    private LocalDate photoDate;

    @Schema(description = "状态（0禁用/1启用）")
    private Integer status;

    @Schema(description = "排序序号")
    private Integer sortOrder;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
