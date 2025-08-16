package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotNull;

/**
 * 店主更新取餐地址 Request VO
 *
 * @author 芋道源码
 */
@Schema(description = "用户 App - 店主更新取餐地址 Request VO")
@Data
public class AppShopkeeperDeliveryPointUpdateReqVO {

    @Schema(description = "取餐点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "取餐点ID不能为空")
    private Long id;

    @Schema(description = "取餐点名称", example = "一号食堂")
    @Length(max = 100, message = "取餐点名称长度不能超过100个字符")
    private String name;

    @Schema(description = "详细地址", example = "教学楼一层大厅")
    @Length(max = 200, message = "详细地址长度不能超过200个字符")
    private String address;

    @Schema(description = "联系电话", example = "13800138000")
    @Length(max = 20, message = "联系电话长度不能超过20个字符")
    private String contactPhone;

    @Schema(description = "备注信息", example = "工作日12:00-13:00可取餐")
    @Length(max = 500, message = "备注信息长度不能超过500个字符")
    private String remark;

    @Schema(description = "状态（1启用/0禁用）", example = "1")
    private Integer status;

    @Schema(description = "排序", example = "1")
    private Integer sort;
}
