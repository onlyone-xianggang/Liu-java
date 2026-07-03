package cn.iocoder.yudao.module.takeout.controller.app.weekmenu;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.app.weekmenu.vo.AppWeekMenuRespVO;
import cn.iocoder.yudao.module.takeout.service.weekmenu.WeekMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 App - 周菜谱")
@RestController
@RequestMapping("/takeout/week-menu")
@Validated
@PermitAll
public class AppTakeoutWeekMenuController {

    @Resource
    private WeekMenuService weekMenuService;

    @GetMapping("/list")
    @Operation(summary = "获得商家周菜谱")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    public CommonResult<List<AppWeekMenuRespVO>> getWeekMenuList(@RequestParam("merchantId") Long merchantId) {
        return success(BeanUtils.toBean(weekMenuService.getWeekMenuListByMerchantId(merchantId), AppWeekMenuRespVO.class));
    }

}
