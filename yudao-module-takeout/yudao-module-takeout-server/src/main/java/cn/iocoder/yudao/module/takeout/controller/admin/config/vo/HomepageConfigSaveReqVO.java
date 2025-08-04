package cn.iocoder.yudao.module.takeout.controller.admin.config.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - 首页配置新增/修改 Request VO")
@Data
public class HomepageConfigSaveReqVO {

    @Schema(description = "配置ID", example = "29672")
    private Long id;

    @Schema(description = "关联商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16263")
    @NotNull(message = "关联商家ID不能为空")
    private Long merchantId;

    @Schema(description = "配置类型（1轮播图/2精选菜系/3推荐商品/4活动配置）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "配置类型不能为空")
    private Integer configType;

    @Schema(description = "配置数据（JSON格式）", requiredMode = Schema.RequiredMode.REQUIRED, 
            example = "{\"images\":[{\"url\":\"xxx\",\"link\":\"yyy\"}]}")
    @NotBlank(message = "配置数据不能为空")
    private String configData;

    @Schema(description = "排序序号", example = "10")
    private Integer sortOrder;

    @Schema(description = "状态（0禁用/1启用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

}