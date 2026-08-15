package cn.iocoder.yudao.module.takeout.controller.app.lunchbox.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 餐盒 Response VO")
@Data
public class AppLunchBoxRespVO {

    @Schema(description = "餐盒ID", example = "12")
    private Long id;

    @Schema(description = "商家ID", example = "1")
    private Long merchantId;

    @Schema(description = "餐盒名称", example = "标准盒 500g")
    private String name;

    @Schema(description = "展示图", example = "https://media.xxx/box.jpg")
    private String img;

    @Schema(description = "容量（克）", example = "500")
    private Integer capacity;

    @Schema(description = "温馨提示")
    private String tips;

    @Schema(description = "是否可微波：1是/0否", example = "1")
    private Integer isMicrowave;

    @Schema(description = "餐盒费（分）", example = "100")
    private Integer price;

    @Schema(description = "状态：0停用/1启用", example = "1")
    private Integer status;

    @Schema(description = "排序", example = "0")
    private Integer sortOrder;

}
