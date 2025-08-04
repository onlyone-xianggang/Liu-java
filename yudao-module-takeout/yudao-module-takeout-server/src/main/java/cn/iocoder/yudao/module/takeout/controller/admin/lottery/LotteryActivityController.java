package cn.iocoder.yudao.module.takeout.controller.admin.lottery;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.lottery.vo.LotteryActivityPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.lottery.vo.LotteryActivityRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.lottery.vo.LotteryActivitySaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.LotteryActivityDO;
import cn.iocoder.yudao.module.takeout.service.lottery.LotteryActivityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;

@Tag(name = "管理后台 - 抽奖活动")
@RestController
@RequestMapping("/takeout/lottery-activity")
@Validated
public class LotteryActivityController {

    @Resource
    private LotteryActivityService lotteryActivityService;

    @PostMapping("/create")
    @Operation(summary = "创建抽奖活动")
    @PreAuthorize("@ss.hasPermission('takeout:lottery-activity:create')")
    public CommonResult<Long> createLotteryActivity(@Valid @RequestBody LotteryActivitySaveReqVO createReqVO) {
        return success(lotteryActivityService.createLotteryActivity(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新抽奖活动")
    @PreAuthorize("@ss.hasPermission('takeout:lottery-activity:update')")
    public CommonResult<Boolean> updateLotteryActivity(@Valid @RequestBody LotteryActivitySaveReqVO updateReqVO) {
        lotteryActivityService.updateLotteryActivity(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除抽奖活动")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('takeout:lottery-activity:delete')")
    public CommonResult<Boolean> deleteLotteryActivity(@RequestParam("id") Long id) {
        lotteryActivityService.deleteLotteryActivity(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得抽奖活动")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:lottery-activity:query')")
    public CommonResult<LotteryActivityRespVO> getLotteryActivity(@RequestParam("id") Long id) {
        LotteryActivityDO lotteryActivity = lotteryActivityService.getLotteryActivity(id);
        return success(BeanUtils.toBean(lotteryActivity, LotteryActivityRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得抽奖活动分页")
    @PreAuthorize("@ss.hasPermission('takeout:lottery-activity:query')")
    public CommonResult<PageResult<LotteryActivityRespVO>> getLotteryActivityPage(@Valid LotteryActivityPageReqVO pageReqVO) {
        PageResult<LotteryActivityDO> pageResult = lotteryActivityService.getLotteryActivityPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, LotteryActivityRespVO.class));
    }

    @GetMapping("/active-list")
    @Operation(summary = "获得当前生效的抽奖活动列表")
    @PreAuthorize("@ss.hasPermission('takeout:lottery-activity:query')")
    public CommonResult<List<LotteryActivityRespVO>> getActiveActivities() {
        List<LotteryActivityDO> list = lotteryActivityService.getActiveActivities();
        return success(BeanUtils.toBean(list, LotteryActivityRespVO.class));
    }

    @GetMapping("/list-by-merchant")
    @Operation(summary = "获得商家的抽奖活动列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:lottery-activity:query')")
    public CommonResult<List<LotteryActivityRespVO>> getActivitiesByMerchantId(@RequestParam("merchantId") Long merchantId) {
        List<LotteryActivityDO> list = lotteryActivityService.getActivitiesByMerchantId(merchantId);
        return success(BeanUtils.toBean(list, LotteryActivityRespVO.class));
    }

    @PostMapping("/update-expired")
    @Operation(summary = "自动更新过期活动状态")
    @PreAuthorize("@ss.hasPermission('takeout:lottery-activity:update')")
    public CommonResult<Integer> updateExpiredActivities() {
        int updateCount = lotteryActivityService.updateExpiredActivities();
        return success(updateCount);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出抽奖活动 Excel")
    @PreAuthorize("@ss.hasPermission('takeout:lottery-activity:export')")
    public void exportLotteryActivityExcel(@Valid LotteryActivityPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<LotteryActivityDO> list = lotteryActivityService.getLotteryActivityPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "抽奖活动.xls", "数据", LotteryActivityRespVO.class,
                        BeanUtils.toBean(list, LotteryActivityRespVO.class));
    }

}