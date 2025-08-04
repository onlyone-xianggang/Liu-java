package cn.iocoder.yudao.module.takeout.controller.admin.lottery;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.lottery.vo.LotteryRecordPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.lottery.vo.LotteryRecordRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.LotteryRecordDO;
import cn.iocoder.yudao.module.takeout.service.lottery.LotteryRecordService;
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

@Tag(name = "管理后台 - 用户抽奖记录")
@RestController
@RequestMapping("/takeout/lottery-record")
@Validated
public class LotteryRecordController {

    @Resource
    private LotteryRecordService lotteryRecordService;

    @GetMapping("/get")
    @Operation(summary = "获得用户抽奖记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:lottery-record:query')")
    public CommonResult<LotteryRecordRespVO> getLotteryRecord(@RequestParam("id") Long id) {
        LotteryRecordDO lotteryRecord = lotteryRecordService.getLotteryRecord(id);
        return success(BeanUtils.toBean(lotteryRecord, LotteryRecordRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得用户抽奖记录分页")
    @PreAuthorize("@ss.hasPermission('takeout:lottery-record:query')")
    public CommonResult<PageResult<LotteryRecordRespVO>> getLotteryRecordPage(@Valid LotteryRecordPageReqVO pageReqVO) {
        PageResult<LotteryRecordDO> pageResult = lotteryRecordService.getLotteryRecordPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, LotteryRecordRespVO.class));
    }

    @GetMapping("/list-by-user-activity")
    @Operation(summary = "获得用户在某个活动的抽奖记录")
    @Parameter(name = "userId", description = "用户ID", required = true, example = "12345")
    @Parameter(name = "activityId", description = "活动ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:lottery-record:query')")
    public CommonResult<List<LotteryRecordRespVO>> getLotteryRecordsByUserAndActivity(
            @RequestParam("userId") Long userId,
            @RequestParam("activityId") Long activityId) {
        List<LotteryRecordDO> list = lotteryRecordService.getLotteryRecordsByUserAndActivity(userId, activityId);
        return success(BeanUtils.toBean(list, LotteryRecordRespVO.class));
    }

    @GetMapping("/winning-records")
    @Operation(summary = "获得用户的中奖记录")
    @Parameter(name = "userId", description = "用户ID", required = true, example = "12345")
    @Parameter(name = "activityId", description = "活动ID", example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:lottery-record:query')")
    public CommonResult<List<LotteryRecordRespVO>> getWinningRecords(
            @RequestParam("userId") Long userId,
            @RequestParam(value = "activityId", required = false) Long activityId) {
        List<LotteryRecordDO> list = lotteryRecordService.getWinningRecords(userId, activityId);
        return success(BeanUtils.toBean(list, LotteryRecordRespVO.class));
    }

    @PostMapping("/process-expired")
    @Operation(summary = "自动处理过期奖品")
    @PreAuthorize("@ss.hasPermission('takeout:lottery-record:update')")
    public CommonResult<Integer> processExpiredPrizes() {
        int processedCount = lotteryRecordService.processExpiredPrizes();
        return success(processedCount);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出用户抽奖记录 Excel")
    @PreAuthorize("@ss.hasPermission('takeout:lottery-record:export')")
    public void exportLotteryRecordExcel(@Valid LotteryRecordPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<LotteryRecordDO> list = lotteryRecordService.getLotteryRecordPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "用户抽奖记录.xls", "数据", LotteryRecordRespVO.class,
                        BeanUtils.toBean(list, LotteryRecordRespVO.class));
    }

}