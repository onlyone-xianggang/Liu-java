package cn.iocoder.yudao.module.takeout.controller.app.category;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.cuisine.vo.CuisineCategoryPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.category.vo.AppCuisineCategoryRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.category.vo.AppBeverageCategoryRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.category.vo.AppMerchantCuisineRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.cuisine.CuisineCategoryDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.beverage.BeverageCategoryDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantCuisineDO;
import cn.iocoder.yudao.module.takeout.service.cuisine.CuisineCategoryService;
import cn.iocoder.yudao.module.takeout.service.beverage.BeverageCategoryService;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantCuisineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 App - 外卖分类")
@RestController
@RequestMapping("/takeout/category")
@Validated
@Slf4j
@PermitAll
public class AppTakeoutCategoryController {

    @Resource
    private CuisineCategoryService cuisineCategoryService;

    @Resource
    private BeverageCategoryService beverageCategoryService;

    @Resource
    private MerchantCuisineService merchantCuisineService;

    @GetMapping("/cuisine/list")
    @Operation(summary = "获得菜系分类列表")
    public CommonResult<List<AppCuisineCategoryRespVO>> getCuisineCategoryList() {
        List<CuisineCategoryDO> list = cuisineCategoryService.getEnabledCuisineCategoryList();
        
        // 过滤启用状态的菜系
        List<AppCuisineCategoryRespVO> result = list.stream()
                .filter(category -> category.getStatus() == 1)
                .map(category -> BeanUtils.toBean(category, AppCuisineCategoryRespVO.class))
                .toList();
        
        return success(result);
    }

    @GetMapping("/beverage/list")
    @Operation(summary = "获得饮品分类列表")
    public CommonResult<List<AppBeverageCategoryRespVO>> getBeverageCategoryList() {
        List<BeverageCategoryDO> list = beverageCategoryService.getEnabledBeverageCategoryList();
        
        // 过滤启用状态的饮品分类
        List<AppBeverageCategoryRespVO> result = list.stream()
                .filter(category -> category.getStatus() == 1)
                .map(this::buildBeverageCategoryRespVO)
                .toList();
        
        return success(result);
    }

    @GetMapping("/merchant-cuisine/list")
    @Operation(summary = "获得商家菜系列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    public CommonResult<List<AppMerchantCuisineRespVO>> getMerchantCuisineList(@RequestParam("merchantId") Long merchantId) {
        List<MerchantCuisineDO> list = merchantCuisineService.getMerchantCuisineListByMerchantId(merchantId);
        
        // 过滤启用状态的商家菜系
        List<AppMerchantCuisineRespVO> result = list.stream()
                .filter(cuisine -> cuisine.getStatus() == 1)
                .map(this::buildMerchantCuisineRespVO)
                .toList();
        
        return success(result);
    }

    @GetMapping("/cuisine/popular")
    @Operation(summary = "获得热门菜系列表")
    @Parameter(name = "limit", description = "数量限制", example = "6")
    public CommonResult<List<AppCuisineCategoryRespVO>> getPopularCuisineList(
            @RequestParam(value = "limit", defaultValue = "6") Integer limit) {
        
        List<CuisineCategoryDO> list = cuisineCategoryService.getEnabledCuisineCategoryList();
        
        // 按排序号排序，取前 limit 个
        List<AppCuisineCategoryRespVO> result = list.stream()
                .filter(category -> category.getStatus() == 1)
                .sorted((c1, c2) -> Integer.compare(c1.getSortOrder(), c2.getSortOrder()))
                .limit(limit)
                .map(category -> BeanUtils.toBean(category, AppCuisineCategoryRespVO.class))
                .toList();
        
        return success(result);
    }

    @GetMapping("/beverage/specifications")
    @Operation(summary = "获得饮品规格列表")
    @Parameter(name = "beverageCategoryId", description = "饮品分类ID", required = true, example = "1")
    public CommonResult<List<String>> getBeverageSpecifications(@RequestParam("beverageCategoryId") Long beverageCategoryId) {
        BeverageCategoryDO beverageCategory = beverageCategoryService.getBeverageCategory(beverageCategoryId);
        
        if (beverageCategory == null || beverageCategory.getStatus() != 1) {
            return success(List.of());
        }
        
        // 解析规格数组（这里假设存储格式为 JSON 字符串）
        // 实际应用中需要根据具体存储格式进行解析
        List<String> specifications = parseBeverageSpecifications(beverageCategory.getSpecifications());
        
        return success(specifications);
    }

    /**
     * 构建饮品分类响应 VO
     */
    private AppBeverageCategoryRespVO buildBeverageCategoryRespVO(BeverageCategoryDO beverageCategory) {
        AppBeverageCategoryRespVO respVO = BeanUtils.toBean(beverageCategory, AppBeverageCategoryRespVO.class);
        
        // 解析规格数组
        List<String> specifications = parseBeverageSpecifications(beverageCategory.getSpecifications());
        respVO.setSpecificationList(specifications);
        respVO.setSpecificationCount(specifications.size());
        
        return respVO;
    }

    /**
     * 构建商家菜系响应 VO
     */
    private AppMerchantCuisineRespVO buildMerchantCuisineRespVO(MerchantCuisineDO merchantCuisine) {
        AppMerchantCuisineRespVO respVO = BeanUtils.toBean(merchantCuisine, AppMerchantCuisineRespVO.class);
        
        // 获取菜系基础信息
        CuisineCategoryDO cuisineCategory = cuisineCategoryService.getCuisineCategory(merchantCuisine.getCuisineId());
        if (cuisineCategory != null) {
            respVO.setCuisineName(cuisineCategory.getName());
            if (respVO.getCoverImage() == null && cuisineCategory.getIconUrl() != null) {
                respVO.setCoverImage(cuisineCategory.getIconUrl());
            }
        }
        
        return respVO;
    }

    /**
     * 解析饮品规格数组
     * TODO: 根据实际存储格式进行解析
     */
    private List<String> parseBeverageSpecifications(String specifications) {
        // 这里是示例代码，实际应该根据 JSON 格式解析
        if (specifications == null || specifications.isEmpty()) {
            return List.of();
        }
        
        try {
            // 假设格式为：["300ml*24", "500ml*24"]
            // 实际应该使用 Jackson 或其他 JSON 库解析
            return List.of(specifications.split(","));
        } catch (Exception e) {
            log.warn("解析饮品规格失败: {}", specifications, e);
            return List.of();
        }
    }

}
