package cn.iocoder.yudao.module.takeout.controller.app.points.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "用户 App - 积分流水分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AppPointsLogPageReqVO extends PageParam {

    @Schema(description = "类型（1获得/2使用）", example = "1")
    private Integer type;

}
