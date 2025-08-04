package cn.iocoder.yudao.module.takeout.controller.admin.inventory;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.inventory.vo.DishInventoryOperateReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.inventory.vo.DishInventoryPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.inventory.vo.DishInventoryRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.inventory.vo.DishInventorySaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.inventory.DishInventoryDO;
import cn.iocoder.yudao.module.takeout.service.inventory.DishInventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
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

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Tag(name = "管理后台 - 菜品库存管理")
@RestController
@RequestMapping("/takeout/dish-inventory")
@Validated
@Slf4j
public class DishInventoryController {

    @Resource
    private DishInventoryService dishInventoryService;

    @PostMapping("/create")
    @Operation(summary = "创建菜品库存")
    @PreAuthorize("@ss.hasPermission('takeout:dish-inventory:create')")
    public CommonResult<Long> createDishInventory(@Valid @RequestBody DishInventorySaveReqVO createReqVO) {
        return success(dishInventoryService.createDishInventory(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新菜品库存")
    @PreAuthorize("@ss.hasPermission('takeout:dish-inventory:update')")
    public CommonResult<Boolean> updateDishInventory(@Valid @RequestBody DishInventorySaveReqVO updateReqVO) {
        dishInventoryService.updateDishInventory(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除菜品库存")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('takeout:dish-inventory:delete')")
    public CommonResult<Boolean> deleteDishInventory(@RequestParam("id") Long id) {
        dishInventoryService.deleteDishInventory(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得菜品库存")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:dish-inventory:query')")
    public CommonResult<DishInventoryRespVO> getDishInventory(@RequestParam("id") Long id) {
        DishInventoryDO inventory = dishInventoryService.getDishInventory(id);
        return success(BeanUtils.toBean(inventory, DishInventoryRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得菜品库存分页")
    @PreAuthorize("@ss.hasPermission('takeout:dish-inventory:query')")
    public CommonResult<PageResult<DishInventoryRespVO>> getDishInventoryPage(@Valid DishInventoryPageReqVO pageReqVO) {
        PageResult<DishInventoryDO> pageResult = dishInventoryService.getDishInventoryPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, DishInventoryRespVO.class));
    }

    @GetMapping("/list-by-merchant-date")
    @Operation(summary = "获取商家指定日期的库存列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @Parameter(name = "inventoryDate", description = "库存日期", required = true, example = "2025-01-01")
    @PreAuthorize("@ss.hasPermission('takeout:dish-inventory:query')")
    public CommonResult<List<DishInventoryRespVO>> getDishInventoryListByMerchantAndDate(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam("inventoryDate") @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY) LocalDate inventoryDate) {
        List<DishInventoryDO> list = dishInventoryService.getDishInventoryListByMerchantAndDate(merchantId, inventoryDate);
        return success(BeanUtils.toBean(list, DishInventoryRespVO.class));
    }

    @PostMapping("/decrease-stock")
    @Operation(summary = "扣减库存")
    @PreAuthorize("@ss.hasPermission('takeout:dish-inventory:operate')")
    public CommonResult<Boolean> decreaseStock(@Valid @RequestBody DishInventoryOperateReqVO operateReqVO) {
        boolean success = dishInventoryService.decreaseStock(operateReqVO);
        return success(success);
    }

    @PostMapping("/increase-stock")
    @Operation(summary = "增加库存")
    @PreAuthorize("@ss.hasPermission('takeout:dish-inventory:operate')")
    public CommonResult<Boolean> increaseStock(@Valid @RequestBody DishInventoryOperateReqVO operateReqVO) {
        boolean success = dishInventoryService.increaseStock(operateReqVO);
        return success(success);
    }

    @PostMapping("/reserve-stock")
    @Operation(summary = "预留库存")
    @PreAuthorize("@ss.hasPermission('takeout:dish-inventory:operate')")
    public CommonResult<Boolean> reserveStock(@Valid @RequestBody DishInventoryOperateReqVO operateReqVO) {
        boolean success = dishInventoryService.reserveStock(operateReqVO);
        return success(success);
    }

    @PostMapping("/release-reserved-stock")
    @Operation(summary = "释放预留库存")
    @PreAuthorize("@ss.hasPermission('takeout:dish-inventory:operate')")
    public CommonResult<Boolean> releaseReservedStock(@Valid @RequestBody DishInventoryOperateReqVO operateReqVO) {
        boolean success = dishInventoryService.releaseReservedStock(operateReqVO);
        return success(success);
    }

    @GetMapping("/check-available")
    @Operation(summary = "检查库存是否充足")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @Parameter(name = "dishId", description = "菜品ID", required = true, example = "2048")
    @Parameter(name = "deliveryPointId", description = "取餐点ID", example = "3072")
    @Parameter(name = "inventoryDate", description = "库存日期", required = true, example = "2025-01-01")
    @Parameter(name = "timeSlot", description = "时段分类", required = true, example = "1")
    @Parameter(name = "quantity", description = "需要数量", required = true, example = "5")
    @PreAuthorize("@ss.hasPermission('takeout:dish-inventory:query')")
    public CommonResult<Boolean> checkStockAvailable(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam("dishId") Long dishId,
            @RequestParam(value = "deliveryPointId", required = false) Long deliveryPointId,
            @RequestParam("inventoryDate") @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY) LocalDate inventoryDate,
            @RequestParam("timeSlot") Integer timeSlot,
            @RequestParam("quantity") Integer quantity) {
        boolean available = dishInventoryService.checkStockAvailable(
                merchantId, dishId, deliveryPointId, inventoryDate, timeSlot, quantity);
        return success(available);
    }

    @PutMapping("/batch-set-total-stock")
    @Operation(summary = "批量设置菜品的总库存")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @Parameter(name = "dishId", description = "菜品ID", required = true, example = "2048")
    @Parameter(name = "totalStock", description = "总库存", required = true, example = "100")
    @PreAuthorize("@ss.hasPermission('takeout:dish-inventory:update')")
    public CommonResult<Boolean> batchSetTotalStock(@RequestParam("merchantId") Long merchantId,
                                                   @RequestParam("dishId") Long dishId,
                                                   @RequestParam("totalStock") Integer totalStock) {
        dishInventoryService.batchSetTotalStock(merchantId, dishId, totalStock);
        return success(true);
    }

    @GetMapping("/low-stock-list")
    @Operation(summary = "获取低库存预警列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @Parameter(name = "threshold", description = "预警阈值", example = "10")
    @PreAuthorize("@ss.hasPermission('takeout:dish-inventory:query')")
    public CommonResult<List<DishInventoryRespVO>> getLowStockList(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam(value = "threshold", defaultValue = "10") Integer threshold) {
        List<DishInventoryDO> list = dishInventoryService.getLowStockList(merchantId, threshold);
        return success(BeanUtils.toBean(list, DishInventoryRespVO.class));
    }

    @DeleteMapping("/clean-expired")
    @Operation(summary = "清理过期库存")
    @Parameter(name = "beforeDate", description = "清理此日期之前的库存", required = true, example = "2025-01-01")
    @PreAuthorize("@ss.hasPermission('takeout:dish-inventory:delete')")
    public CommonResult<Integer> cleanExpiredInventory(
            @RequestParam("beforeDate") @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY) LocalDate beforeDate) {
        int cleanedCount = dishInventoryService.cleanExpiredInventory(beforeDate);
        return success(cleanedCount);
    }

    @GetMapping("/total-stock-by-dish")
    @Operation(summary = "获取菜品的总库存")
    @Parameter(name = "dishId", description = "菜品ID", required = true, example = "2048")
    @Parameter(name = "inventoryDate", description = "库存日期", required = true, example = "2025-01-01")
    @PreAuthorize("@ss.hasPermission('takeout:dish-inventory:query')")
    public CommonResult<Long> getTotalStockByDish(
            @RequestParam("dishId") Long dishId,
            @RequestParam("inventoryDate") @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY) LocalDate inventoryDate) {
        Long totalStock = dishInventoryService.getTotalStockByDish(dishId, inventoryDate);
        return success(totalStock);
    }

    @GetMapping("/remaining-stock-by-dish")
    @Operation(summary = "获取菜品的剩余库存")
    @Parameter(name = "dishId", description = "菜品ID", required = true, example = "2048")
    @Parameter(name = "inventoryDate", description = "库存日期", required = true, example = "2025-01-01")
    @PreAuthorize("@ss.hasPermission('takeout:dish-inventory:query')")
    public CommonResult<Long> getRemainingStockByDish(
            @RequestParam("dishId") Long dishId,
            @RequestParam("inventoryDate") @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY) LocalDate inventoryDate) {
        Long remainingStock = dishInventoryService.getRemainingStockByDish(dishId, inventoryDate);
        return success(remainingStock);
    }

    @PostMapping("/init-dish-inventory")
    @Operation(summary = "初始化菜品库存")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @Parameter(name = "dishId", description = "菜品ID", required = true, example = "2048")
    @Parameter(name = "days", description = "初始化天数", required = true, example = "7")
    @Parameter(name = "dailyStock", description = "每日库存", required = true, example = "50")
    @PreAuthorize("@ss.hasPermission('takeout:dish-inventory:create')")
    public CommonResult<Boolean> initDishInventory(@RequestParam("merchantId") Long merchantId,
                                                  @RequestParam("dishId") Long dishId,
                                                  @RequestParam("days") Integer days,
                                                  @RequestParam("dailyStock") Integer dailyStock) {
        dishInventoryService.initDishInventory(merchantId, dishId, days, dailyStock);
        return success(true);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出菜品库存管理 Excel")
    @PreAuthorize("@ss.hasPermission('takeout:dish-inventory:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportDishInventoryExcel(@Valid DishInventoryPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DishInventoryDO> list = dishInventoryService.getDishInventoryList(pageReqVO);
        // 导出 Excel
        ExcelUtils.write(response, "菜品库存管理.xls", "数据", DishInventoryRespVO.class,
                        BeanUtils.toBean(list, DishInventoryRespVO.class));
    }

}