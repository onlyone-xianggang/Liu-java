package cn.iocoder.yudao.module.takeout.controller.admin.config.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 店铺配置分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class TakeoutConfigPageReqVO extends PageParam {

    @Schema(description = "商家ID", example = "1")
    private Long merchantId;

    @Schema(description = "配置键", example = "carousel")
    private String configKey;

    @Schema(description = "状态（0禁用/1启用）", example = "1")
    private Integer status;

}
