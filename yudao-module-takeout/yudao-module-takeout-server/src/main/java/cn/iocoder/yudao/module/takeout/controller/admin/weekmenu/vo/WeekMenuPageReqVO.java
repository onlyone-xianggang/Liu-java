package cn.iocoder.yudao.module.takeout.controller.admin.weekmenu.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 周菜谱分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WeekMenuPageReqVO extends PageParam {

    @Schema(description = "商家ID", example = "1")
    private Long merchantId;

    @Schema(description = "星期几", example = "0")
    private Integer dayOfWeek;

    @Schema(description = "状态", example = "1")
    private Integer status;

}
