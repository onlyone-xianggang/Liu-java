package cn.iocoder.yudao.module.takeout.controller.admin.cuisine;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.cuisine.vo.CuisineCategoryPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.cuisine.vo.CuisineCategoryRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.cuisine.vo.CuisineCategorySaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.cuisine.CuisineCategoryDO;
import cn.iocoder.yudao.module.takeout.service.cuisine.CuisineCategoryService;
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

@Tag(name = "管理后台 - 菜系字典")
@RestController
@RequestMapping("/takeout/cuisine-category")
@Validated
@Slf4j
public class CuisineCategoryController {

    @Resource
    private CuisineCategoryService cuisineCategoryService;

    @PostMapping("/create")
    @Operation(summary = "创建菜系字典")
    @PreAuthorize("@ss.hasPermission('takeout:cuisine-category:create')")
    public CommonResult<Long> createCuisineCategory(@Valid @RequestBody CuisineCategorySaveReqVO createReqVO) {
        return success(cuisineCategoryService.createCuisineCategory(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新菜系字典")
    @PreAuthorize("@ss.hasPermission('takeout:cuisine-category:update')")
    public CommonResult<Boolean> updateCuisineCategory(@Valid @RequestBody CuisineCategorySaveReqVO updateReqVO) {
        cuisineCategoryService.updateCuisineCategory(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除菜系字典")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('takeout:cuisine-category:delete')")
    public CommonResult<Boolean> deleteCuisineCategory(@RequestParam("id") Long id) {
        cuisineCategoryService.deleteCuisineCategory(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得菜系字典")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:cuisine-category:query')")
    public CommonResult<CuisineCategoryRespVO> getCuisineCategory(@RequestParam("id") Long id) {
        CuisineCategoryDO cuisineCategory = cuisineCategoryService.getCuisineCategory(id);
        return success(BeanUtils.toBean(cuisineCategory, CuisineCategoryRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得菜系字典分页")
    @PreAuthorize("@ss.hasPermission('takeout:cuisine-category:query')")
    public CommonResult<PageResult<CuisineCategoryRespVO>> getCuisineCategoryPage(@Valid CuisineCategoryPageReqVO pageReqVO) {
        PageResult<CuisineCategoryDO> pageResult = cuisineCategoryService.getCuisineCategoryPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CuisineCategoryRespVO.class));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得启用的菜系字典列表")
    public CommonResult<List<CuisineCategoryRespVO>> getEnabledCuisineCategoryList() {
        List<CuisineCategoryDO> list = cuisineCategoryService.getEnabledCuisineCategoryList();
        return success(BeanUtils.toBean(list, CuisineCategoryRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出菜系字典 Excel")
    @PreAuthorize("@ss.hasPermission('takeout:cuisine-category:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportCuisineCategoryExcel(@Valid CuisineCategoryPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CuisineCategoryDO> list = cuisineCategoryService.getCuisineCategoryList(pageReqVO);
        // 导出 Excel
        ExcelUtils.write(response, "菜系字典.xls", "数据", CuisineCategoryRespVO.class,
                        BeanUtils.toBean(list, CuisineCategoryRespVO.class));
    }

}