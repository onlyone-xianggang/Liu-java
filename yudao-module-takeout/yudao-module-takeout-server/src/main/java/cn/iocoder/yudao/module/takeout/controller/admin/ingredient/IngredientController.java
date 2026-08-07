package cn.iocoder.yudao.module.takeout.controller.admin.ingredient;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.ingredient.vo.IngredientPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.ingredient.vo.IngredientRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.ingredient.vo.IngredientSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.ingredient.IngredientDO;
import cn.iocoder.yudao.module.takeout.service.ingredient.IngredientService;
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

@Deprecated
@Tag(name = "管理后台 - 每日食材（已废弃）")
@RestController
@RequestMapping("/takeout/ingredient")
@Validated
public class IngredientController {

    @Resource
    private IngredientService ingredientService;

    @Deprecated
    @PostMapping("/create")
    @Operation(summary = "创建每日食材（已废弃）", deprecated = true)
    @PreAuthorize("@ss.hasPermission('takeout:ingredient:create')")
    public CommonResult<Long> createIngredient(@Valid @RequestBody IngredientSaveReqVO createReqVO) {
        return success(ingredientService.createIngredient(createReqVO));
    }

    @Deprecated
    @PutMapping("/update")
    @Operation(summary = "更新每日食材（已废弃）", deprecated = true)
    @PreAuthorize("@ss.hasPermission('takeout:ingredient:update')")
    public CommonResult<Boolean> updateIngredient(@Valid @RequestBody IngredientSaveReqVO updateReqVO) {
        ingredientService.updateIngredient(updateReqVO);
        return success(true);
    }

    @Deprecated
    @DeleteMapping("/delete")
    @Operation(summary = "删除每日食材（已废弃）", deprecated = true)
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('takeout:ingredient:delete')")
    public CommonResult<Boolean> deleteIngredient(@RequestParam("id") Long id) {
        ingredientService.deleteIngredient(id);
        return success(true);
    }

    @Deprecated
    @GetMapping("/get")
    @Operation(summary = "获得每日食材（已废弃）", deprecated = true)
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('takeout:ingredient:query')")
    public CommonResult<IngredientRespVO> getIngredient(@RequestParam("id") Long id) {
        IngredientDO ingredient = ingredientService.getIngredient(id);
        return success(BeanUtils.toBean(ingredient, IngredientRespVO.class));
    }

    @Deprecated
    @GetMapping("/page")
    @Operation(summary = "获得每日食材分页（已废弃）", deprecated = true)
    @PreAuthorize("@ss.hasPermission('takeout:ingredient:query')")
    public CommonResult<PageResult<IngredientRespVO>> getIngredientPage(@Valid IngredientPageReqVO pageReqVO) {
        PageResult<IngredientDO> pageResult = ingredientService.getIngredientPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, IngredientRespVO.class));
    }

    @Deprecated
    @GetMapping("/list-by-merchant")
    @Operation(summary = "获得商家的每日食材列表（已废弃）", deprecated = true)
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('takeout:ingredient:query')")
    public CommonResult<List<IngredientRespVO>> getIngredientListByMerchantId(@RequestParam("merchantId") Long merchantId) {
        List<IngredientDO> list = ingredientService.getIngredientListByMerchantId(merchantId);
        return success(BeanUtils.toBean(list, IngredientRespVO.class));
    }

    @Deprecated
    @PutMapping("/update-status")
    @Operation(summary = "更新每日食材状态（已废弃）", deprecated = true)
    @Parameter(name = "id", description = "食材ID", required = true, example = "1")
    @Parameter(name = "status", description = "状态（0禁用/1启用）", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('takeout:ingredient:update')")
    public CommonResult<Boolean> updateIngredientStatus(@RequestParam("id") Long id,
                                                        @RequestParam("status") Integer status) {
        ingredientService.updateIngredientStatus(id, status);
        return success(true);
    }

    @Deprecated
    @GetMapping("/export-excel")
    @Operation(summary = "导出每日食材 Excel（已废弃）", deprecated = true)
    @PreAuthorize("@ss.hasPermission('takeout:ingredient:export')")
    public void exportIngredientExcel(@Valid IngredientPageReqVO pageReqVO,
                                      HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<IngredientDO> list = ingredientService.getIngredientPage(pageReqVO).getList();
        ExcelUtils.write(response, "每日食材.xls", "数据", IngredientRespVO.class,
                BeanUtils.toBean(list, IngredientRespVO.class));
    }

}
