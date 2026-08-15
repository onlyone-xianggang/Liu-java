package cn.iocoder.yudao.module.takeout.controller.app.lunchbox;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.app.lunchbox.vo.AppLunchBoxRespVO;
import cn.iocoder.yudao.module.takeout.service.lunchbox.LunchBoxService;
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

@Tag(name = "用户 App - 餐盒")
@RestController
@RequestMapping("/takeout/lunch-box")
@Validated
@PermitAll
public class AppTakeoutLunchBoxController {

    @Resource
    private LunchBoxService lunchBoxService;

    @GetMapping("/list")
    @Operation(summary = "获得商家启用餐盒列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    public CommonResult<List<AppLunchBoxRespVO>> getEnabledList(@RequestParam("merchantId") Long merchantId) {
        return success(BeanUtils.toBean(lunchBoxService.getEnabledListByMerchantId(merchantId), AppLunchBoxRespVO.class));
    }

}
