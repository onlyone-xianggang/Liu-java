package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 店主取餐地址信息 Response VO
 *
 * @author 芋道源码
 */
@Schema(description = "用户 App - 店主取餐地址信息 Response VO")
@Data
public class AppShopkeeperDeliveryPointRespVO {

    @Schema(description = "取餐点ID", example = "1")
    private Long id;

    @Schema(description = "商家ID", example = "1")
    private Long merchantId;

    @Schema(description = "取餐点名称", example = "一号食堂")
    private String name;

    @Schema(description = "详细地址", example = "教学楼一层大厅")
    private String address;

    @Schema(description = "联系电话", example = "13800138000")
    private String contactPhone;

    @Schema(description = "备注信息", example = "工作日12:00-13:00可取餐")
    private String remark;

    @Schema(description = "状态（1启用/0禁用）", example = "1")
    private Integer status;

    @Schema(description = "排序", example = "1")
    private Integer sort;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
