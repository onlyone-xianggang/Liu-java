package cn.iocoder.yudao.module.takeout.controller.admin.beverage;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.beverage.vo.BeverageCategoryPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.beverage.vo.BeverageCategoryRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.beverage.vo.BeverageCategorySaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.beverage.BeverageCategoryDO;
import cn.iocoder.yudao.module.takeout.service.beverage.BeverageCategoryService;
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

@Tag(name = "管理后台 - 饮品分类字典")
@RestController
@RequestMapping("/takeout/beverage-category")
@Validated
@Slf4j
public class BeverageCategoryController {

    @Resource
    private BeverageCategoryService beverageCategoryService;

    @PostMapping("/create")
    @Operation(summary = "创建饮品分类字典")
    @PreAuthorize("@ss.hasPermission('takeout:beverage-category:create')")
    public CommonResult<Long> createBeverageCategory(@Valid @RequestBody BeverageCategorySaveReqVO createReqVO) {
        return success(beverageCategoryService.createBeverageCategory(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新饮品分类字典")
    @PreAuthorize("@ss.hasPermission('takeout:beverage-category:update')")
    public CommonResult<Boolean> updateBeverageCategory(@Valid @RequestBody BeverageCategorySaveReqVO updateReqVO) {
        beverageCategoryService.updateBeverageCategory(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除饮品分类字典")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('takeout:beverage-category:delete')")
    public CommonResult<Boolean> deleteBeverageCategory(@RequestParam("id") Long id) {
        beverageCategoryService.deleteBeverageCategory(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得饮品分类字典")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:beverage-category:query')")
    public CommonResult<BeverageCategoryRespVO> getBeverageCategory(@RequestParam("id") Long id) {
        BeverageCategoryDO beverageCategory = beverageCategoryService.getBeverageCategory(id);
        return success(BeanUtils.toBean(beverageCategory, BeverageCategoryRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得饮品分类字典分页")
    @PreAuthorize("@ss.hasPermission('takeout:beverage-category:query')")
    public CommonResult<PageResult<BeverageCategoryRespVO>> getBeverageCategoryPage(@Valid BeverageCategoryPageReqVO pageReqVO) {
        PageResult<BeverageCategoryDO> pageResult = beverageCategoryService.getBeverageCategoryPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, BeverageCategoryRespVO.class));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得启用的饮品分类字典列表")
    public CommonResult<List<BeverageCategoryRespVO>> getEnabledBeverageCategoryList() {
        List<BeverageCategoryDO> list = beverageCategoryService.getEnabledBeverageCategoryList();
        return success(BeanUtils.toBean(list, BeverageCategoryRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出饮品分类字典 Excel")
    @PreAuthorize("@ss.hasPermission('takeout:beverage-category:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportBeverageCategoryExcel(@Valid BeverageCategoryPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<BeverageCategoryDO> list = beverageCategoryService.getBeverageCategoryList(pageReqVO);
        // 导出 Excel
        ExcelUtils.write(response, "饮品分类字典.xls", "数据", BeverageCategoryRespVO.class,
                        BeanUtils.toBean(list, BeverageCategoryRespVO.class));
    }

}