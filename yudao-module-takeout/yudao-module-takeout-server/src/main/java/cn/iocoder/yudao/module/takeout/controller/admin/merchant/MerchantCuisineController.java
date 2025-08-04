package cn.iocoder.yudao.module.takeout.controller.admin.merchant;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantCuisinePageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantCuisineRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantCuisineSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantCuisineDO;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantCuisineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 商家菜系关联")
@RestController
@RequestMapping("/takeout/merchant-cuisine")
@Validated
@Slf4j
public class MerchantCuisineController {

    @Resource
    private MerchantCuisineService merchantCuisineService;

    @PostMapping("/create")
    @Operation(summary = "创建商家菜系关联")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-cuisine:create')")
    public CommonResult<Long> createMerchantCuisine(@Valid @RequestBody MerchantCuisineSaveReqVO createReqVO) {
        return success(merchantCuisineService.createMerchantCuisine(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新商家菜系关联")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-cuisine:update')")
    public CommonResult<Boolean> updateMerchantCuisine(@Valid @RequestBody MerchantCuisineSaveReqVO updateReqVO) {
        merchantCuisineService.updateMerchantCuisine(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除商家菜系关联")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('takeout:merchant-cuisine:delete')")
    public CommonResult<Boolean> deleteMerchantCuisine(@RequestParam("id") Long id) {
        merchantCuisineService.deleteMerchantCuisine(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得商家菜系关联")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-cuisine:query')")
    public CommonResult<MerchantCuisineRespVO> getMerchantCuisine(@RequestParam("id") Long id) {
        MerchantCuisineDO merchantCuisine = merchantCuisineService.getMerchantCuisine(id);
        return success(BeanUtils.toBean(merchantCuisine, MerchantCuisineRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得商家菜系关联分页")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-cuisine:query')")
    public CommonResult<PageResult<MerchantCuisineRespVO>> getMerchantCuisinePage(@Valid MerchantCuisinePageReqVO pageReqVO) {
        PageResult<MerchantCuisineDO> pageResult = merchantCuisineService.getMerchantCuisinePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, MerchantCuisineRespVO.class));
    }

    @GetMapping("/list-by-merchant")
    @Operation(summary = "获得商家的菜系列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-cuisine:query')")
    public CommonResult<List<MerchantCuisineRespVO>> getMerchantCuisineListByMerchant(@RequestParam("merchantId") Long merchantId) {
        List<MerchantCuisineDO> list = merchantCuisineService.getMerchantCuisineListByMerchantId(merchantId);
        return success(BeanUtils.toBean(list, MerchantCuisineRespVO.class));
    }

    @PostMapping("/batch-create")
    @Operation(summary = "批量创建商家菜系关联")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-cuisine:create')")
    public CommonResult<Boolean> batchCreateMerchantCuisines(@RequestParam("merchantId") Long merchantId,
                                                            @RequestBody List<Long> cuisineIds) {
        merchantCuisineService.batchCreateMerchantCuisines(merchantId, cuisineIds);
        return success(true);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出商家菜系关联 Excel")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-cuisine:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportMerchantCuisineExcel(@Valid MerchantCuisinePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<MerchantCuisineDO> list = merchantCuisineService.getMerchantCuisineList(pageReqVO);
        // 导出 Excel
        ExcelUtils.write(response, "商家菜系关联.xls", "数据", MerchantCuisineRespVO.class,
                        BeanUtils.toBean(list, MerchantCuisineRespVO.class));
    }

}