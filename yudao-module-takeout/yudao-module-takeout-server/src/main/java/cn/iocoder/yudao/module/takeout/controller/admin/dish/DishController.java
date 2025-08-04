package cn.iocoder.yudao.module.takeout.controller.admin.dish;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.dish.vo.DishPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.dish.vo.DishRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.dish.vo.DishSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishDO;
import cn.iocoder.yudao.module.takeout.service.dish.DishService;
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
import java.math.BigDecimal;
import java.util.List;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 外卖菜品")
@RestController
@RequestMapping("/takeout/dish")
@Validated
@Slf4j
public class DishController {

    @Resource
    private DishService dishService;

    @PostMapping("/create")
    @Operation(summary = "创建菜品")
    @PreAuthorize("@ss.hasPermission('takeout:dish:create')")
    public CommonResult<Long> createDish(@Valid @RequestBody DishSaveReqVO createReqVO) {
        return success(dishService.createDish(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新菜品")
    @PreAuthorize("@ss.hasPermission('takeout:dish:update')")
    public CommonResult<Boolean> updateDish(@Valid @RequestBody DishSaveReqVO updateReqVO) {
        dishService.updateDish(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除菜品")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('takeout:dish:delete')")
    public CommonResult<Boolean> deleteDish(@RequestParam("id") Long id) {
        dishService.deleteDish(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得菜品")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:dish:query')")
    public CommonResult<DishRespVO> getDish(@RequestParam("id") Long id) {
        DishDO dish = dishService.getDish(id);
        return success(BeanUtils.toBean(dish, DishRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得菜品分页")
    @PreAuthorize("@ss.hasPermission('takeout:dish:query')")
    public CommonResult<PageResult<DishRespVO>> getDishPage(@Valid DishPageReqVO pageReqVO) {
        PageResult<DishDO> pageResult = dishService.getDishPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, DishRespVO.class));
    }

    @GetMapping("/list-by-merchant")
    @Operation(summary = "获得商家的菜品列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:dish:query')")
    public CommonResult<List<DishRespVO>> getDishListByMerchant(@RequestParam("merchantId") Long merchantId) {
        List<DishDO> list = dishService.getDishListByMerchantId(merchantId);
        return success(BeanUtils.toBean(list, DishRespVO.class));
    }

    @GetMapping("/list-by-cuisine")
    @Operation(summary = "获得菜系的菜品列表")
    @Parameter(name = "merchantCuisineId", description = "商家菜系ID", required = true, example = "2048")
    @PreAuthorize("@ss.hasPermission('takeout:dish:query')")
    public CommonResult<List<DishRespVO>> getDishListByCuisine(@RequestParam("merchantCuisineId") Long merchantCuisineId) {
        List<DishDO> list = dishService.getDishListByMerchantCuisineId(merchantCuisineId);
        return success(BeanUtils.toBean(list, DishRespVO.class));
    }

    @GetMapping("/recommended-list")
    @Operation(summary = "获得推荐菜品列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @Parameter(name = "limit", description = "限制数量", example = "10")
    @PreAuthorize("@ss.hasPermission('takeout:dish:query')")
    public CommonResult<List<DishRespVO>> getRecommendedDishList(@RequestParam("merchantId") Long merchantId,
                                                                @RequestParam(value = "limit", defaultValue = "10") Integer limit) {
        List<DishDO> list = dishService.getRecommendedDishList(merchantId, limit);
        return success(BeanUtils.toBean(list, DishRespVO.class));
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新菜品状态")
    @Parameter(name = "id", description = "菜品ID", required = true, example = "1024")
    @Parameter(name = "status", description = "状态", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('takeout:dish:update')")
    public CommonResult<Boolean> updateDishStatus(@RequestParam("id") Long id, 
                                                  @RequestParam("status") Integer status) {
        dishService.updateDishStatus(id, status);
        return success(true);
    }

    @PutMapping("/update-rating")
    @Operation(summary = "更新菜品评分")
    @Parameter(name = "id", description = "菜品ID", required = true, example = "1024")
    @Parameter(name = "rating", description = "评分", required = true, example = "4.5")
    @PreAuthorize("@ss.hasPermission('takeout:dish:update')")
    public CommonResult<Boolean> updateDishRating(@RequestParam("id") Long id, 
                                                  @RequestParam("rating") BigDecimal rating) {
        dishService.updateDishRating(id, rating);
        return success(true);
    }

    @PutMapping("/increase-sales")
    @Operation(summary = "增加菜品销量")
    @Parameter(name = "id", description = "菜品ID", required = true, example = "1024")
    @Parameter(name = "quantity", description = "销量", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('takeout:dish:update')")
    public CommonResult<Boolean> increaseDishSales(@RequestParam("id") Long id, 
                                                   @RequestParam("quantity") Integer quantity) {
        dishService.increaseDishSales(id, quantity);
        return success(true);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出菜品 Excel")
    @PreAuthorize("@ss.hasPermission('takeout:dish:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportDishExcel(@Valid DishPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DishDO> list = dishService.getDishList(pageReqVO);
        // 导出 Excel
        ExcelUtils.write(response, "菜品.xls", "数据", DishRespVO.class,
                        BeanUtils.toBean(list, DishRespVO.class));
    }

}