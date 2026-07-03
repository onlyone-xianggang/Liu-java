package cn.iocoder.yudao.module.takeout.controller.app.points;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.app.points.vo.AppPointsLogPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.points.vo.AppPointsLogRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.points.vo.AppPointsSummaryRespVO;
import cn.iocoder.yudao.module.takeout.service.points.TakeoutPointsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 外卖积分")
@RestController
@RequestMapping("/takeout/points")
@Validated
@Slf4j
public class AppTakeoutPointsController {

    @Resource
    private TakeoutPointsService takeoutPointsService;

    @GetMapping("/summary")
    @Operation(summary = "获得积分概览")
    public CommonResult<AppPointsSummaryRespVO> getSummary() {
        return success(takeoutPointsService.getSummary(getLoginUserId()));
    }

    @GetMapping("/log/page")
    @Operation(summary = "获得积分流水分页")
    public CommonResult<PageResult<AppPointsLogRespVO>> getLogPage(@Valid AppPointsLogPageReqVO pageReqVO) {
        return success(takeoutPointsService.getLogPage(getLoginUserId(), pageReqVO));
    }

}
