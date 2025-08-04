package cn.iocoder.yudao.module.takeout.controller.app.dish;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.app.dish.vo.AppDishDetailRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.dish.vo.AppDishPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.dish.vo.AppDishRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishDO;
import cn.iocoder.yudao.module.takeout.service.dish.DishService;
import cn.iocoder.yudao.module.takeout.service.inventory.DishInventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 App - 外卖菜品")
@RestController
@RequestMapping("/takeout/dish")
@Validated
@Slf4j
public class AppTakeoutDishController {

    @Resource
    private DishService dishService;

    @Resource
    private DishInventoryService dishInventoryService;

    @GetMapping("/page")
    @Operation(summary = "获得菜品分页列表")
    public CommonResult<PageResult<AppDishRespVO>> getDishPage(@Valid AppDishPageReqVO pageReqVO) {
        PageResult<DishDO> pageResult = dishService.getDishPage(
                BeanUtils.toBean(pageReqVO, cn.iocoder.yudao.module.takeout.controller.admin.dish.vo.DishPageReqVO.class));
        
        // 转换为 App 端 VO，只返回已上架的菜品
        List<AppDishRespVO> list = pageResult.getList().stream()
                .filter(dish -> dish.getStatus() == 1) // 只返回已上架的菜品
                .map(this::buildDishRespVO)
                .toList();
        
        return success(new PageResult<>(list, pageResult.getTotal()));
    }

    @GetMapping("/list-by-merchant")
    @Operation(summary = "获得商家的菜品列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    public CommonResult<List<AppDishRespVO>> getDishListByMerchant(@RequestParam("merchantId") Long merchantId) {
        List<DishDO> dishList = dishService.getDishListByMerchantId(merchantId);
        
        // 过滤已上架的菜品
        List<AppDishRespVO> list = dishList.stream()
                .filter(dish -> dish.getStatus() == 1)
                .map(this::buildDishRespVO)
                .toList();
        
        return success(list);
    }

    @GetMapping("/list-by-cuisine")
    @Operation(summary = "获得指定菜系的菜品列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @Parameter(name = "merchantCuisineId", description = "商家菜系ID", required = true, example = "1")
    public CommonResult<List<AppDishRespVO>> getDishListByCuisine(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam("merchantCuisineId") Long merchantCuisineId) {
        
        // 构建查询条件
        cn.iocoder.yudao.module.takeout.controller.admin.dish.vo.DishPageReqVO reqVO = 
                new cn.iocoder.yudao.module.takeout.controller.admin.dish.vo.DishPageReqVO();
        reqVO.setMerchantId(merchantId);
        reqVO.setMerchantCuisineId(merchantCuisineId);
        reqVO.setStatus(1); // 只查询已上架的菜品
        
        PageResult<DishDO> pageResult = dishService.getDishPage(reqVO);
        
        List<AppDishRespVO> list = pageResult.getList().stream()
                .map(this::buildDishRespVO)
                .toList();
        
        return success(list);
    }

    @GetMapping("/recommended")
    @Operation(summary = "获得推荐菜品列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @Parameter(name = "limit", description = "数量限制", example = "10")
    public CommonResult<List<AppDishRespVO>> getRecommendedDishes(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam(value = "limit", defaultValue = "10") Integer limit) {
        
        List<DishDO> dishList = dishService.getRecommendedDishList(merchantId, limit);
        
        List<AppDishRespVO> list = dishList.stream()
                .map(this::buildDishRespVO)
                .toList();
        
        return success(list);
    }

    @GetMapping("/get")
    @Operation(summary = "获得菜品详情")
    @Parameter(name = "id", description = "菜品编号", required = true, example = "1024")
    public CommonResult<AppDishDetailRespVO> getDish(@RequestParam("id") Long id) {
        DishDO dish = dishService.getDish(id);
        if (dish == null || dish.getStatus() != 1) {
            return success(null);
        }

        AppDishDetailRespVO respVO = BeanUtils.toBean(dish, AppDishDetailRespVO.class);
        
        // 设置封面图片（取第一张图片）
        if (dish.getCoverImages() != null && !dish.getCoverImages().isEmpty()) {
            // 假设 coverImages 是 JSON 字符串，需要解析
            respVO.setCoverImage(dish.getCoverImages()); // 这里需要根据实际存储格式调整
        }
        
        // 获取今日库存信息
        LocalDate today = LocalDate.now();
        Long totalStock = dishInventoryService.getTotalStockByDish(id, today);
        Long remainingStock = dishInventoryService.getRemainingStockByDish(id, today);
        
        respVO.setTotalStock(totalStock != null ? totalStock.intValue() : 0);
        respVO.setRemainingStock(remainingStock != null ? remainingStock.intValue() : 0);
        respVO.setInStock(remainingStock != null && remainingStock > 0);
        
        return success(respVO);
    }

    @GetMapping("/check-availability")
    @Operation(summary = "检查菜品可用性")
    @Parameter(name = "dishId", description = "菜品ID", required = true, example = "1024")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1")
    @Parameter(name = "quantity", description = "需要数量", required = true, example = "2")
    @Parameter(name = "timeSlot", description = "时段（1午餐/2晚餐）", required = true, example = "1")
    public CommonResult<Boolean> checkDishAvailability(
            @RequestParam("dishId") Long dishId,
            @RequestParam("merchantId") Long merchantId,
            @RequestParam("quantity") Integer quantity,
            @RequestParam("timeSlot") Integer timeSlot) {
        
        LocalDate today = LocalDate.now();
        boolean available = dishInventoryService.checkStockAvailable(
                merchantId, dishId, null, today, timeSlot, quantity);
        
        return success(available);
    }

    /**
     * 构建菜品响应 VO
     */
    private AppDishRespVO buildDishRespVO(DishDO dish) {
        AppDishRespVO respVO = BeanUtils.toBean(dish, AppDishRespVO.class);
        
        // 设置封面图片（取第一张图片）
        if (dish.getCoverImages() != null && !dish.getCoverImages().isEmpty()) {
            respVO.setCoverImage(dish.getCoverImages()); // 需要根据实际存储格式调整
        }
        
        // 检查今日库存
        LocalDate today = LocalDate.now();
        Long remainingStock = dishInventoryService.getRemainingStockByDish(dish.getId(), today);
        respVO.setInStock(remainingStock != null && remainingStock > 0);
        
        return respVO;
    }

}