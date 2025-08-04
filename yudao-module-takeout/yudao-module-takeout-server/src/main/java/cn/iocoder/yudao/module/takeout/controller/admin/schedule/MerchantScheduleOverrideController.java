package cn.iocoder.yudao.module.takeout.controller.admin.schedule;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.schedule.vo.MerchantScheduleOverridePageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.schedule.vo.MerchantScheduleOverrideRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.schedule.vo.MerchantScheduleOverrideSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.schedule.MerchantScheduleOverrideDO;
import cn.iocoder.yudao.module.takeout.service.schedule.MerchantScheduleOverrideService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;

@Tag(name = "管理后台 - 商家特殊日期时间规则覆盖")
@RestController
@RequestMapping("/takeout/merchant-schedule-override")
@Validated
public class MerchantScheduleOverrideController {

    @Resource
    private MerchantScheduleOverrideService merchantScheduleOverrideService;

    @PostMapping("/create")
    @Operation(summary = "创建商家特殊日期时间规则覆盖")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-schedule-override:create')")
    public CommonResult<Long> createMerchantScheduleOverride(@Valid @RequestBody MerchantScheduleOverrideSaveReqVO createReqVO) {
        return success(merchantScheduleOverrideService.createMerchantScheduleOverride(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新商家特殊日期时间规则覆盖")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-schedule-override:update')")
    public CommonResult<Boolean> updateMerchantScheduleOverride(@Valid @RequestBody MerchantScheduleOverrideSaveReqVO updateReqVO) {
        merchantScheduleOverrideService.updateMerchantScheduleOverride(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除商家特殊日期时间规则覆盖")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('takeout:merchant-schedule-override:delete')")
    public CommonResult<Boolean> deleteMerchantScheduleOverride(@RequestParam("id") Long id) {
        merchantScheduleOverrideService.deleteMerchantScheduleOverride(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得商家特殊日期时间规则覆盖")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-schedule-override:query')")
    public CommonResult<MerchantScheduleOverrideRespVO> getMerchantScheduleOverride(@RequestParam("id") Long id) {
        MerchantScheduleOverrideDO scheduleOverride = merchantScheduleOverrideService.getMerchantScheduleOverride(id);
        return success(BeanUtils.toBean(scheduleOverride, MerchantScheduleOverrideRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得商家特殊日期时间规则覆盖分页")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-schedule-override:query')")
    public CommonResult<PageResult<MerchantScheduleOverrideRespVO>> getMerchantScheduleOverridePage(@Valid MerchantScheduleOverridePageReqVO pageReqVO) {
        PageResult<MerchantScheduleOverrideDO> pageResult = merchantScheduleOverrideService.getMerchantScheduleOverridePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, MerchantScheduleOverrideRespVO.class));
    }

    @GetMapping("/list-by-date-range")
    @Operation(summary = "获得商家在指定日期范围内的特殊规则列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @Parameter(name = "startDate", description = "开始日期", required = true, example = "2023-12-01")
    @Parameter(name = "endDate", description = "结束日期", required = true, example = "2023-12-31")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-schedule-override:query')")
    public CommonResult<List<MerchantScheduleOverrideRespVO>> getMerchantScheduleOverrideListByDateRange(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam("startDate") @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY) LocalDate endDate) {
        List<MerchantScheduleOverrideDO> list = merchantScheduleOverrideService.getMerchantScheduleOverrideListByDateRange(
                merchantId, startDate, endDate);
        return success(BeanUtils.toBean(list, MerchantScheduleOverrideRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出商家特殊日期时间规则覆盖 Excel")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-schedule-override:export')")
    public void exportMerchantScheduleOverrideExcel(@Valid MerchantScheduleOverridePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<MerchantScheduleOverrideDO> list = merchantScheduleOverrideService.getMerchantScheduleOverridePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "商家特殊日期时间规则覆盖.xls", "数据", MerchantScheduleOverrideRespVO.class,
                        BeanUtils.toBean(list, MerchantScheduleOverrideRespVO.class));
    }

}