package cn.iocoder.yudao.module.takeout.controller.admin.schedule;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.schedule.vo.MerchantSchedulePageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.schedule.vo.MerchantScheduleRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.schedule.vo.MerchantScheduleSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.schedule.MerchantScheduleDO;
import cn.iocoder.yudao.module.takeout.service.schedule.MerchantScheduleService;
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

@Tag(name = "管理后台 - 商家接单时间规则")
@RestController
@RequestMapping("/takeout/merchant-schedule")
@Validated
public class MerchantScheduleController {

    @Resource
    private MerchantScheduleService merchantScheduleService;

    @PostMapping("/create")
    @Operation(summary = "创建商家接单时间规则")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-schedule:create')")
    public CommonResult<Long> createMerchantSchedule(@Valid @RequestBody MerchantScheduleSaveReqVO createReqVO) {
        return success(merchantScheduleService.createMerchantSchedule(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新商家接单时间规则")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-schedule:update')")
    public CommonResult<Boolean> updateMerchantSchedule(@Valid @RequestBody MerchantScheduleSaveReqVO updateReqVO) {
        merchantScheduleService.updateMerchantSchedule(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除商家接单时间规则")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('takeout:merchant-schedule:delete')")
    public CommonResult<Boolean> deleteMerchantSchedule(@RequestParam("id") Long id) {
        merchantScheduleService.deleteMerchantSchedule(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得商家接单时间规则")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-schedule:query')")
    public CommonResult<MerchantScheduleRespVO> getMerchantSchedule(@RequestParam("id") Long id) {
        MerchantScheduleDO merchantSchedule = merchantScheduleService.getMerchantSchedule(id);
        return success(BeanUtils.toBean(merchantSchedule, MerchantScheduleRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得商家接单时间规则分页")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-schedule:query')")
    public CommonResult<PageResult<MerchantScheduleRespVO>> getMerchantSchedulePage(@Valid MerchantSchedulePageReqVO pageReqVO) {
        PageResult<MerchantScheduleDO> pageResult = merchantScheduleService.getMerchantSchedulePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, MerchantScheduleRespVO.class));
    }

    @GetMapping("/list-by-merchant")
    @Operation(summary = "获得商家的接单时间规则列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-schedule:query')")
    public CommonResult<List<MerchantScheduleRespVO>> getMerchantScheduleListByMerchantId(@RequestParam("merchantId") Long merchantId) {
        List<MerchantScheduleDO> list = merchantScheduleService.getMerchantScheduleListByMerchantId(merchantId);
        return success(BeanUtils.toBean(list, MerchantScheduleRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出商家接单时间规则 Excel")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-schedule:export')")
    public void exportMerchantScheduleExcel(@Valid MerchantSchedulePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<MerchantScheduleDO> list = merchantScheduleService.getMerchantSchedulePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "商家接单时间规则.xls", "数据", MerchantScheduleRespVO.class,
                        BeanUtils.toBean(list, MerchantScheduleRespVO.class));
    }

}