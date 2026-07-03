package cn.iocoder.yudao.module.takeout.controller.app.weekmenu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Schema(description = "用户 App - 周菜谱 Response VO")
@Data
public class AppWeekMenuRespVO {

    private Long id;
    private Long merchantId;
    private Integer dayOfWeek;
    private List<Map<String, Object>> menuList;
    private Integer status;

}
