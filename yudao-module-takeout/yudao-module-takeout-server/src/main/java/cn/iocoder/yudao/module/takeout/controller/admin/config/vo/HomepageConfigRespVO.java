package cn.iocoder.yudao.module.takeout.controller.admin.config.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "管理后台 - 首页配置 Response VO")
@Data
public class HomepageConfigRespVO {

    @Schema(description = "配置ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "29672")
    private Long id;

    @Schema(description = "关联商家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16263")
    private Long merchantId;

    @Schema(description = "配置类型（1轮播图/2精选菜系/3推荐商品/4活动配置）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer configType;

    @Schema(description = "配置数据（JSON格式）", requiredMode = Schema.RequiredMode.REQUIRED, 
            example = "{\"images\":[{\"url\":\"xxx\",\"link\":\"yyy\"}]}")
    private Map<String, Object> configData;

    @Schema(description = "排序序号", example = "10")
    private Integer sortOrder;

    @Schema(description = "状态（0禁用/1启用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}