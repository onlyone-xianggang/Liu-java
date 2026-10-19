package cn.iocoder.yudao.module.takeout.controller.app.dish;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.app.dish.vo.AppDishDetailRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.dish.vo.AppDishPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.dish.vo.AppDishRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.dish.vo.AppDishLikeReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishLikeDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantCuisineDO;
import cn.iocoder.yudao.module.takeout.service.dish.DishService;
import cn.iocoder.yudao.module.takeout.service.dish.DishLikeService;
import cn.iocoder.yudao.module.takeout.service.inventory.DishInventoryService;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantCuisineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 外卖菜品")
@RestController
@RequestMapping("/takeout/dish")
@Validated
@Slf4j
public class AppTakeoutDishController {

    @Resource
    private DishService dishService;

    @Resource
    private DishLikeService dishLikeService;

    @Resource
    private DishInventoryService dishInventoryService;

    @Resource
    private MerchantCuisineService merchantCuisineService;

    @GetMapping("/page")
    @Operation(summary = "获得菜品分页列表")
    @PermitAll
    public CommonResult<PageResult<AppDishRespVO>> getDishPage(@Valid AppDishPageReqVO pageReqVO) {
        PageResult<DishDO> pageResult = dishService.getDishPage(
                BeanUtils.toBean(pageReqVO, cn.iocoder.yudao.module.takeout.controller.admin.dish.vo.DishPageReqVO.class));
        
        // 转换为 App 端 VO，只返回已上架的菜品
        List<DishDO> onShelf = pageResult.getList().stream()
                .filter(dish -> dish.getStatus() == 1) // 只返回已上架的菜品
                .toList();
        
        return success(new PageResult<>(buildDishRespVOList(onShelf), pageResult.getTotal()));
    }

    @GetMapping("/list-by-merchant")
    @Operation(summary = "获得商家的菜品列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @Parameter(name = "lunchBoxId", description = "餐盒ID（推荐传入，按盒过滤）")
    @PermitAll
    public CommonResult<List<AppDishRespVO>> getDishListByMerchant(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam(value = "lunchBoxId", required = false) Long lunchBoxId) {
        List<DishDO> dishList = lunchBoxId != null
                ? dishService.getDishListByMerchantIdAndLunchBoxId(merchantId, lunchBoxId)
                : dishService.getDishListByMerchantId(merchantId);
        
        // 过滤已上架的菜品
        List<DishDO> onShelf = dishList.stream()
                .filter(dish -> dish.getStatus() == 1)
                .toList();
        
        return success(buildDishRespVOList(onShelf));
    }

    @GetMapping("/list")
    @Operation(summary = "获得指定餐盒下的菜品列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    @Parameter(name = "lunchBoxId", description = "餐盒ID", required = true)
    @PermitAll
    public CommonResult<List<AppDishRespVO>> getDishListByLunchBox(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam("lunchBoxId") Long lunchBoxId) {
        List<DishDO> onShelf = dishService.getDishListByMerchantIdAndLunchBoxId(merchantId, lunchBoxId).stream()
                .filter(dish -> dish.getStatus() != null && dish.getStatus() == 1)
                .toList();
        return success(buildDishRespVOList(onShelf));
    }

    @GetMapping("/list-all")
    @Operation(summary = "获得商家全部餐盒菜品（含 menuVersion，供前端缓存）")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    @PermitAll
    public CommonResult<Map<String, Object>> getDishListAll(@RequestParam("merchantId") Long merchantId) {
        List<DishDO> dishList = dishService.getDishListByMerchantId(merchantId).stream()
                .filter(dish -> dish.getStatus() != null && dish.getStatus() == 1)
                .toList();
        String menuVersion = dishList.stream()
                .map(DishDO::getUpdateTime)
                .filter(t -> t != null)
                .max(java.util.Comparator.naturalOrder())
                .map(t -> String.valueOf(t.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()))
                .orElse("0");
        Map<String, Object> result = new HashMap<>();
        result.put("menuVersion", menuVersion);
        result.put("list", buildDishRespVOList(dishList));
        return success(result);
    }

    @GetMapping("/list-by-cuisine")
    @Operation(summary = "获得指定菜系的菜品列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @Parameter(name = "merchantCuisineId", description = "商家菜系主键ID，或本店自定义 cuisineId", required = true, example = "1")
    @PermitAll
    public CommonResult<List<AppDishRespVO>> getDishListByCuisine(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam("merchantCuisineId") Long merchantCuisineId) {

        MerchantCuisineDO cuisine = merchantCuisineService.resolveMerchantCuisine(merchantId, merchantCuisineId);
        if (cuisine == null) {
            return success(List.of());
        }

        // 构建查询条件（落库关联主键）
        cn.iocoder.yudao.module.takeout.controller.admin.dish.vo.DishPageReqVO reqVO = 
                new cn.iocoder.yudao.module.takeout.controller.admin.dish.vo.DishPageReqVO();
        reqVO.setMerchantId(merchantId);
        reqVO.setMerchantCuisineId(cuisine.getId());
        reqVO.setStatus(1); // 只查询已上架的菜品
        
        PageResult<DishDO> pageResult = dishService.getDishPage(reqVO);
        
        return success(buildDishRespVOList(pageResult.getList()));
    }

    @GetMapping("/recommended")
    @Operation(summary = "获得推荐菜品列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @Parameter(name = "limit", description = "数量限制", example = "10")
    @PermitAll
    public CommonResult<List<AppDishRespVO>> getRecommendedDishes(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam(value = "limit", defaultValue = "10") Integer limit) {
        
        List<DishDO> dishList = dishService.getRecommendedDishList(merchantId, limit);
        
        return success(buildDishRespVOList(dishList));
    }

    @GetMapping("/get")
    @Operation(summary = "获得菜品详情")
    @Parameter(name = "id", description = "菜品编号", required = true, example = "1024")
    @PermitAll
    public CommonResult<AppDishDetailRespVO> getDish(@RequestParam("id") Long id) {
        DishDO dish = dishService.getDish(id);
        if (dish == null || dish.getStatus() != 1) {
            return success(null);
        }

        AppDishDetailRespVO respVO = BeanUtils.toBean(dish, AppDishDetailRespVO.class);
        if (respVO.getFramePrice() == null) {
            respVO.setFramePrice(dish.getBeveragePrice() != null ? dish.getBeveragePrice() : dish.getUnitPrice());
        }
        
        // 设置封面图片（取第一张图片）
        if (dish.getCoverImages() != null && !dish.getCoverImages().isEmpty()) {
            respVO.setCoverImage(dish.getCoverImages().get(0));
        } else {
            respVO.setCoverImage("");
        }

        if (dish.getMerchantCuisineId() != null) {
            MerchantCuisineDO cuisine = merchantCuisineService.getMerchantCuisine(dish.getMerchantCuisineId());
            if (cuisine != null) {
                respVO.setCuisineName(cuisine.getName());
            }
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
    @PermitAll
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

    private List<AppDishRespVO> buildDishRespVOList(List<DishDO> dishes) {
        if (dishes == null || dishes.isEmpty()) {
            return List.of();
        }
        Map<Long, String> cuisineNameMap = resolveCuisineNameMap(dishes);
        return dishes.stream().map(dish -> buildDishRespVO(dish, cuisineNameMap)).toList();
    }

    private Map<Long, String> resolveCuisineNameMap(List<DishDO> dishes) {
        Set<Long> merchantIds = dishes.stream()
                .map(DishDO::getMerchantId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, String> map = new HashMap<>();
        for (Long merchantId : merchantIds) {
            for (MerchantCuisineDO cuisine :
                    merchantCuisineService.getMerchantCuisineManageListByMerchantId(merchantId)) {
                map.put(cuisine.getId(), cuisine.getName());
            }
        }
        return map;
    }

    /**
     * 构建菜品响应 VO
     */
    private AppDishRespVO buildDishRespVO(DishDO dish, Map<Long, String> cuisineNameMap) {
        AppDishRespVO respVO = BeanUtils.toBean(dish, AppDishRespVO.class);
        if (respVO.getFramePrice() == null) {
            respVO.setFramePrice(dish.getBeveragePrice() != null ? dish.getBeveragePrice() : dish.getUnitPrice());
        }
        
        // 设置封面图片（取第一张图片）
        if (dish.getCoverImages() != null && !dish.getCoverImages().isEmpty()) {
            respVO.setCoverImage(dish.getCoverImages());
        } else {
            respVO.setCoverImage(null);
        }

        if (dish.getMerchantCuisineId() != null && cuisineNameMap != null) {
            respVO.setCuisineName(cuisineNameMap.get(dish.getMerchantCuisineId()));
        }
        
        // 检查今日库存
        LocalDate today = LocalDate.now();
        Long remainingStock = dishInventoryService.getRemainingStockByDish(dish.getId(), today);
        respVO.setInStock(remainingStock != null && remainingStock > 0);
        
        return respVO;
    }

    @PostMapping("/like")
    @Operation(summary = "菜品点赞/踩")
    public CommonResult<Boolean> likeDish(@Valid @RequestBody AppDishLikeReqVO likeReqVO) {
        Long userId = getLoginUserId();
        
        try {
            boolean success = dishLikeService.likeDish(
                    likeReqVO.getDishId(), 
                    userId, 
                    likeReqVO.getLikeType(), 
                    likeReqVO.getRating(), 
                    likeReqVO.getComment()
            );
            return success(success);
        } catch (Exception e) {
            log.error("菜品点赞失败，菜品ID: {}, 用户ID: {}, 操作类型: {}", 
                    likeReqVO.getDishId(), userId, likeReqVO.getLikeType(), e);
            return success(false);
        }
    }

    @DeleteMapping("/unlike")
    @Operation(summary = "取消菜品点赞/踩")
    @Parameter(name = "dishId", description = "菜品ID", required = true, example = "1024")
    public CommonResult<Boolean> unlikeDish(@RequestParam("dishId") Long dishId) {
        Long userId = getLoginUserId();
        
        try {
            boolean success = dishLikeService.unlikeDish(dishId, userId);
            return success(success);
        } catch (Exception e) {
            log.error("取消菜品点赞失败，菜品ID: {}, 用户ID: {}", dishId, userId, e);
            return success(false);
        }
    }

    @GetMapping("/like-status")
    @Operation(summary = "获取菜品点赞状态")
    @Parameter(name = "dishId", description = "菜品ID", required = true, example = "1024")
    @PermitAll
    public CommonResult<Map<String, Object>> getDishLikeStatus(@RequestParam("dishId") Long dishId) {
        Long userId = getLoginUserId();
        Map<String, Object> result = new HashMap<>();
        result.put("dishId", dishId);
        if (userId == null) {
            result.put("likeType", null);
            result.put("rating", null);
            result.put("comment", null);
            return success(result);
        }

        DishLikeDO dishLike = dishLikeService.getUserDishLikeStatus(dishId, userId);
        if (dishLike != null) {
            result.put("likeType", dishLike.getLikeType());
            result.put("rating", dishLike.getRating());
            result.put("comment", dishLike.getComment());
        } else {
            result.put("likeType", null);
            result.put("rating", null);
            result.put("comment", null);
        }

        return success(result);
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取菜品统计信息")
    @Parameter(name = "dishId", description = "菜品ID", required = true, example = "1024")
    @PermitAll
    public CommonResult<Map<String, Object>> getDishStatistics(@RequestParam("dishId") Long dishId) {
        DishDO dish = dishService.getDish(dishId);
        if (dish == null || dish.getStatus() != 1) {
            return success(Map.of("likeCount", 0, "dislikeCount", 0, "averageRating", null));
        }

        Map<String, Object> result = new HashMap<>();
        result.put("likeCount", dish.getLikeCount() != null ? dish.getLikeCount() : 0);
        result.put("dislikeCount", dish.getDislikeCount() != null ? dish.getDislikeCount() : 0);
        result.put("averageRating", dish.getAverageRating());

        return success(result);
    }

}