package cn.iocoder.yudao.module.takeout.controller.app.category;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.cuisine.vo.CuisineCategoryPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.category.vo.AppCuisineCategoryRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.category.vo.AppBeverageOptionRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.category.vo.AppMerchantCuisineRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.cuisine.CuisineCategoryDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantCuisineDO;
import cn.iocoder.yudao.module.takeout.service.cuisine.CuisineCategoryService;
import cn.iocoder.yudao.module.takeout.service.beverage.BuiltinBeverageCatalog;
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
    @Operation(summary = "获得内置饮品名称及规格列表")
    public CommonResult<List<AppBeverageOptionRespVO>> getBeverageCategoryList() {
        return success(BuiltinBeverageCatalog.list());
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
    @Operation(summary = "获得饮品规格列表（与 list 中对应项的 children 相同）")
    @Parameter(name = "beverageCategoryId", description = "内置饮品ID（与 list 的 id 一致）", required = true, example = "0")
    public CommonResult<List<String>> getBeverageSpecifications(@RequestParam("beverageCategoryId") Long beverageCategoryId) {
        return success(BuiltinBeverageCatalog.specifications(beverageCategoryId));
    }

    /**
     * 构建商家菜系响应 VO
     */
    private AppMerchantCuisineRespVO buildMerchantCuisineRespVO(MerchantCuisineDO merchantCuisine) {
        AppMerchantCuisineRespVO respVO = BeanUtils.toBean(merchantCuisine, AppMerchantCuisineRespVO.class);
        // 展示名优先用店主上传的 name
        respVO.setCuisineName(merchantCuisine.getName());
        CuisineCategoryDO cuisineCategory = cuisineCategoryService.getCuisineCategory(merchantCuisine.getCuisineId());
        if (cuisineCategory != null) {
            respVO.setBaseCuisineName(cuisineCategory.getName());
            if ((respVO.getCoverImage() == null || respVO.getCoverImage().isBlank())
                    && cuisineCategory.getIconUrl() != null) {
                respVO.setCoverImage(cuisineCategory.getIconUrl());
            }
        }
        return respVO;
    }

}
