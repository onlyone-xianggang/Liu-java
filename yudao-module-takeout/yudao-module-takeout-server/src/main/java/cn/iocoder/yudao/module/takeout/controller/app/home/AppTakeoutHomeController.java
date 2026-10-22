package cn.iocoder.yudao.module.takeout.controller.app.home;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.takeout.controller.app.album.AlbumConvert;
import cn.iocoder.yudao.module.takeout.controller.app.album.vo.AppAlbumRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.config.vo.AppCarouselRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.home.vo.*;
import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.category.CategoryDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.config.HomepageConfigDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.announcement.MerchantAnnouncementDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.ingredient.IngredientDO;
import cn.iocoder.yudao.module.takeout.service.config.HomepageConfigService;
import cn.iocoder.yudao.module.takeout.service.config.TakeoutConfigService;
import cn.iocoder.yudao.module.takeout.service.dish.DishService;
import cn.iocoder.yudao.module.takeout.service.category.CategoryService;
import cn.iocoder.yudao.module.takeout.service.announcement.MerchantAnnouncementService;
import cn.iocoder.yudao.module.takeout.service.ingredient.IngredientAlbumService;
import cn.iocoder.yudao.module.takeout.service.ingredient.IngredientService;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantCuisineService;
import cn.iocoder.yudao.module.takeout.service.shopenv.ShopEnvAlbumService;
import cn.iocoder.yudao.module.takeout.util.TakeoutCarouselConfigUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantCuisineDO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 用户 App - 首页数据
 *
 * @author 芋道源码
 */
@Tag(name = "用户 App - 首页数据")
@RestController
@RequestMapping("/takeout/home")
@Validated
@Slf4j
@PermitAll
public class AppTakeoutHomeController {

    private static final Long DEFAULT_MERCHANT_ID = 1L;

    @Resource
    private HomepageConfigService homepageConfigService;

    @Resource
    private TakeoutConfigService takeoutConfigService;

    @Resource
    private DishService dishService;

    @Resource
    private CategoryService categoryService;

    @Resource
    private MerchantAnnouncementService merchantAnnouncementService;

    @Resource
    private MerchantCuisineService merchantCuisineService;

    @Resource
    private IngredientService ingredientService;

    @Resource
    private IngredientAlbumService ingredientAlbumService;

    @Resource
    private ShopEnvAlbumService shopEnvAlbumService;

    @GetMapping("/data")
    @Operation(summary = "获取首页数据")
    @Parameter(name = "merchantId", description = "商家ID，未传时默认 1（单商家模式）", example = "1")
    public CommonResult<AppHomeDataRespVO> getHomeData(
            @RequestParam(value = "merchantId", required = false) Long merchantId) {
        Long mid = resolveMerchantId(merchantId);
        AppHomeDataRespVO respVO = new AppHomeDataRespVO();
        
        // 获取轮播图
        respVO.setImgList(getCarouselImages(mid));
        
        // 获取通知
        respVO.setNotice(getLatestNotice(mid));
        
        // 获取精选菜系
        respVO.setSelectedCuisineList(getSelectedCuisinesInternal(mid));
        
        // 获取今日推荐
        respVO.setRecommendationList(getTodayRecommendations(mid));

        // 旧字段保留为空列表，避免旧客户端 NPE；请用 ingredientAlbum / shopEnvAlbum
        respVO.setIngredientList(Collections.emptyList());
        respVO.setIngredientAlbum(AlbumConvert.fromIngredient(ingredientAlbumService.getLatest(mid)));
        respVO.setShopEnvAlbum(AlbumConvert.fromShopEnv(shopEnvAlbumService.getLatest(mid)));
        
        return success(respVO);
    }

    @Deprecated
    @GetMapping("/ingredients")
    @Operation(summary = "获取今日食材（已废弃，请用 ingredientAlbum）", deprecated = true)
    @Parameter(name = "merchantId", description = "商家ID", example = "1")
    public CommonResult<List<AppHomeIngredientRespVO>> getIngredients(
            @RequestParam(value = "merchantId", required = false) Long merchantId) {
        return success(getTodayIngredients(resolveMerchantId(merchantId)));
    }

    @GetMapping("/carousel")
    @Operation(summary = "获取轮播图列表")
    @Parameter(name = "merchantId", description = "商家ID", example = "1")
    public CommonResult<List<String>> getCarousel(
            @RequestParam(value = "merchantId", required = false) Long merchantId) {
        List<String> carouselList = getCarouselImages(resolveMerchantId(merchantId));
        return success(carouselList);
    }

    @GetMapping("/notice")
    @Operation(summary = "获取最新通知")
    @Parameter(name = "merchantId", description = "商家ID", example = "1")
    public CommonResult<String> getNotice(
            @RequestParam(value = "merchantId", required = false) Long merchantId) {
        String notice = getLatestNotice(resolveMerchantId(merchantId));
        return success(notice);
    }

    @GetMapping("/selected-cuisines")
    @Operation(summary = "获取精选菜系")
    @Parameter(name = "merchantId", description = "商家ID", example = "1")
    public CommonResult<List<AppSelectedCuisineRespVO>> getSelectedCuisines(
            @RequestParam(value = "merchantId", required = false) Long merchantId) {
        List<AppSelectedCuisineRespVO> cuisineList = getSelectedCuisinesInternal(resolveMerchantId(merchantId));
        return success(cuisineList);
    }

    @GetMapping("/recommendations")
    @Operation(summary = "获取今日推荐")
    @Parameter(name = "merchantId", description = "商家ID", example = "1")
    public CommonResult<List<AppRecommendationRespVO>> getRecommendations(
            @RequestParam(value = "merchantId", required = false) Long merchantId) {
        List<AppRecommendationRespVO> recommendationList = getTodayRecommendations(resolveMerchantId(merchantId));
        return success(recommendationList);
    }

    // ==================== 私有方法 ====================

    private Long resolveMerchantId(Long merchantId) {
        return merchantId != null && merchantId > 0 ? merchantId : DEFAULT_MERCHANT_ID;
    }

    /**
     * 获取轮播图 URL 列表。
     * <p>
     * 与店主端 / {@code /config/carousel} 对齐：优先 {@code takeout_config.carousel}，
     * 再兼容旧数据 {@code homepage_config}（config_type=1）。
     */
    private List<String> getCarouselImages(Long merchantId) {
        try {
            // 1) 店主维护的权威配置（takeout_config.config_key=carousel）
            String configValue = takeoutConfigService.getConfigValueWithFallback(merchantId, "carousel");
            List<AppCarouselRespVO> fromConfig = TakeoutCarouselConfigUtils.parse(configValue);
            if (!fromConfig.isEmpty()) {
                return fromConfig.stream()
                        .map(AppCarouselRespVO::getImageUrl)
                        .filter(url -> url != null && !url.isBlank())
                        .collect(Collectors.toList());
            }

            // 2) 兼容旧 homepage_config 轮播
            List<HomepageConfigDO> configList =
                    homepageConfigService.getHomepageConfigListByMerchantAndType(merchantId, 1);
            if (configList != null && !configList.isEmpty()) {
                List<String> imageUrls = configList.stream()
                        .filter(config -> config.getStatus() != null && config.getStatus() == 1)
                        .sorted((a, b) -> Integer.compare(
                                a.getSortOrder() != null ? a.getSortOrder() : 0,
                                b.getSortOrder() != null ? b.getSortOrder() : 0))
                        .map(config -> parseImageUrlFromConfig(config.getConfigData()))
                        .filter(url -> url != null && !url.isEmpty())
                        .collect(Collectors.toList());
                if (!imageUrls.isEmpty()) {
                    return imageUrls;
                }
            }

            log.warn("没有找到有效的轮播图配置，返回默认轮播图, merchantId={}", merchantId);
            return getDefaultCarouselImages();
        } catch (Exception e) {
            log.error("获取轮播图失败, merchantId={}", merchantId, e);
            return getDefaultCarouselImages();
        }
    }

    /**
     * 获取最新通知
     */
    private String getLatestNotice(Long merchantId) {
        try {
            List<MerchantAnnouncementDO> announcementList =
                    merchantAnnouncementService.getMerchantAnnouncementListByMerchantId(merchantId);
            if (announcementList != null && !announcementList.isEmpty()) {
                MerchantAnnouncementDO latestAnnouncement = announcementList.get(0);
                return latestAnnouncement.getTitle() + " - " + latestAnnouncement.getContent();
            }
        } catch (Exception e) {
            log.error("获取最新通知失败", e);
        }
        
        // 返回默认通知
        return "重大消息，本店铺今日开业活动，今日凡在本店定餐的客户一律8.8折，活动时限为三天，另外，抽奖折扣卷等同时生效~！";
    }

    /**
     * 获取精选菜系（内部方法）— 优先读本店 homepage_config type=2
     */
    private List<AppSelectedCuisineRespVO> getSelectedCuisinesInternal(Long merchantId) {
        try {
            List<HomepageConfigDO> configList =
                    homepageConfigService.getHomepageConfigListByMerchantAndType(merchantId, 2);
            if (configList != null && !configList.isEmpty()) {
                List<AppSelectedCuisineRespVO> cuisineList = configList.stream()
                        .map(this::parseSelectedCuisineFromConfig)
                        .filter(vo -> vo != null && vo.getName() != null && !vo.getName().isEmpty())
                        .collect(Collectors.toList());
                if (!cuisineList.isEmpty()) {
                    return cuisineList;
                }
            }

            List<MerchantCuisineDO> merchantCuisineList =
                    merchantCuisineService.getMerchantCuisineListByMerchantId(merchantId);
            if (merchantCuisineList != null && !merchantCuisineList.isEmpty()) {
                return merchantCuisineList.stream()
                        .filter(cuisine -> cuisine.getStatus() == null || cuisine.getStatus() == 1)
                        .sorted((a, b) -> Integer.compare(
                                a.getSortOrder() != null ? a.getSortOrder() : 0,
                                b.getSortOrder() != null ? b.getSortOrder() : 0))
                        .limit(3)
                        .map(cuisine -> {
                            AppSelectedCuisineRespVO cuisineVO = new AppSelectedCuisineRespVO();
                            cuisineVO.setId(cuisine.getId());
                            cuisineVO.setCuisine(cuisine.getId().intValue());
                            cuisineVO.setName(cuisine.getName());
                            cuisineVO.setImg(cuisine.getCoverImage() != null ? cuisine.getCoverImage() : getDefaultCategoryImage());
                            return cuisineVO;
                        })
                        .collect(Collectors.toList());
            }

            // 兜底：平台菜系分类
            List<CategoryDO> categoryList = categoryService.getPopularCategories(3);
            return categoryList.stream()
                    .map(category -> {
                        AppSelectedCuisineRespVO cuisineVO = new AppSelectedCuisineRespVO();
                        cuisineVO.setId(category.getId());
                        cuisineVO.setCuisine(category.getId().intValue());
                        cuisineVO.setImg(category.getImageUrl() != null ? category.getImageUrl() : getDefaultCategoryImage());
                        cuisineVO.setName(category.getName());
                        return cuisineVO;
                    })
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取精选菜系失败", e);
            return getDefaultSelectedCuisines();
        }
    }

    /**
     * 获取今日食材（仅今日创建且启用）
     */
    private List<AppHomeIngredientRespVO> getTodayIngredients(Long merchantId) {
        try {
            List<IngredientDO> list = ingredientService.getTodayIngredientList(merchantId);
            return BeanUtils.toBean(list, AppHomeIngredientRespVO.class);
        } catch (Exception e) {
            log.error("获取今日食材失败", e);
            return List.of();
        }
    }

    /**
     * 获取今日推荐 — 优先读本店 homepage_config type=3，否则推荐菜
     */
    private List<AppRecommendationRespVO> getTodayRecommendations(Long merchantId) {
        try {
            List<HomepageConfigDO> productConfigs =
                    homepageConfigService.getHomepageConfigListByMerchantAndType(merchantId, 3);
            if (productConfigs != null && !productConfigs.isEmpty()) {
                Map<Long, MerchantCuisineDO> cuisineById = cuisineById(merchantId);
                List<AppRecommendationRespVO> fromConfig = productConfigs.stream()
                        .map(config -> parseRecommendationFromConfig(config, cuisineById))
                        .filter(vo -> vo != null && vo.getName() != null)
                        .collect(Collectors.toList());
                if (!fromConfig.isEmpty()) {
                    return fromConfig;
                }
            }

            List<DishDO> dishList = dishService.getRecommendedDishList(merchantId, 3);
            Map<Long, MerchantCuisineDO> cuisineById = cuisineById(merchantId);
            return dishList.stream()
                    .map(dish -> toRecommendation(dish, cuisineById))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取今日推荐失败", e);
            return getDefaultTodayRecommendations();
        }
    }

    private AppRecommendationRespVO parseRecommendationFromConfig(HomepageConfigDO config,
                                                                   Map<Long, MerchantCuisineDO> cuisineById) {
        Map<String, Object> configData = config.getConfigData();
        if (configData == null || configData.isEmpty()) {
            return null;
        }
        Object dishIdObj = configData.get("dishId");
        if (dishIdObj != null) {
            Long dishId = Long.valueOf(dishIdObj.toString());
            DishDO dish = dishService.getDish(dishId);
            if (dish != null) {
                // 首页配置只决定推荐哪道菜；名称、图片、价格、描述以菜品当前数据为准
                return toRecommendation(dish, cuisineById);
            }
            // 菜品已删除时不再回退配置快照，避免首页继续展示旧图旧价
            return null;
        }
        AppRecommendationRespVO vo = new AppRecommendationRespVO();
        Object nameObj = configData.get("name");
        if (nameObj != null) {
            vo.setName(nameObj.toString());
        }
        Object imgObj = configData.get("img");
        vo.setImg(imgObj != null && !imgObj.toString().isBlank() ? imgObj.toString() : getDefaultDishImage());
        vo.setPrompt("店主精选推荐");
        vo.setPrice(new BigDecimal("0.00"));
        return vo.getName() != null && !vo.getName().isEmpty() ? vo : null;
    }

    private Map<Long, MerchantCuisineDO> cuisineById(Long merchantId) {
        if (merchantId == null) {
            return Map.of();
        }
        return merchantCuisineService.getMerchantCuisineManageListByMerchantId(merchantId)
                .stream()
                .collect(Collectors.toMap(MerchantCuisineDO::getId, cuisine -> cuisine, (a, b) -> a));
    }

    private AppRecommendationRespVO toRecommendation(DishDO dish, Map<Long, MerchantCuisineDO> cuisineById) {
        AppRecommendationRespVO vo = new AppRecommendationRespVO();
        vo.setId(dish.getId());
        vo.setName(dish.getName());
        Long merchantCuisineId = dish.getMerchantCuisineId();
        vo.setMerchantCuisineId(merchantCuisineId);
        MerchantCuisineDO cuisine = merchantCuisineId == null || cuisineById == null
                ? null : cuisineById.get(merchantCuisineId);
        if (cuisine != null) {
            Long shownId = cuisine.getCuisineId() != null ? cuisine.getCuisineId() : merchantCuisineId;
            vo.setCuisine(shownId.intValue());
            vo.setCuisineName(cuisine.getName());
        } else if (merchantCuisineId != null) {
            vo.setCuisine(merchantCuisineId.intValue());
        }
        String prompt = firstText(dish.getDescription(), dish.getTips());
        vo.setPrompt(prompt != null ? prompt : "美味佳肴，值得品尝");
        if (dish.getCoverImages() != null && !dish.getCoverImages().isEmpty()
                && dish.getCoverImages().get(0) != null && !dish.getCoverImages().get(0).isBlank()) {
            vo.setImg(dish.getCoverImages().get(0));
        } else {
            vo.setImg(getDefaultDishImage());
        }
        vo.setPrice(fenToYuan(firstPositive(dish.getFramePrice(), dish.getStandardPrice(),
                dish.getBeveragePrice(), dish.getSmallPortionPrice())));
        return vo;
    }

    private static String firstText(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }

    private static Integer firstPositive(Integer... values) {
        if (values == null) {
            return null;
        }
        for (Integer value : values) {
            if (value != null && value > 0) {
                return value;
            }
        }
        return null;
    }

    private static BigDecimal fenToYuan(Integer fen) {
        if (fen == null || fen <= 0) {
            return new BigDecimal("0.00");
        }
        return new BigDecimal(fen).divide(new BigDecimal(100));
    }



    /**
     * 获取默认分类图片
     */
    private String getDefaultCategoryImage() {
        return "http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/b64107fc02f1df02716260a70445472f8f31fb544f86a605210bef88d00749ae.jpg";
    }

    /**
     * 获取默认菜品图片
     */
    private String getDefaultDishImage() {
        return "http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/6d45774b5cc0a6b25773ba5b400332dce8ca38a2471d52555bd343384f6d0e5e.jpg";
    }

    /**
     * 获取默认精选菜系
     */
    private List<AppSelectedCuisineRespVO> getDefaultSelectedCuisines() {
        return List.of(
            createDefaultCuisine(1L, 1, "川菜", "http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/b64107fc02f1df02716260a70445472f8f31fb544f86a605210bef88d00749ae.jpg"),
            createDefaultCuisine(2L, 2, "粤菜", "http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/6d45774b5cc0a6b25773ba5b400332dce8ca38a2471d52555bd343384f6d0e5e.jpg"),
            createDefaultCuisine(3L, 3, "湘菜", "http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/dd3d4e44da69688f72ea0851979fcfd6fd3bdf7ee205db87fa2536b248d7152a.jpg")
        );
    }

    /**
     * 获取默认今日推荐
     */
    private List<AppRecommendationRespVO> getDefaultTodayRecommendations() {
        return List.of(
            createDefaultRecommendation(1L, "麻婆斗虎", 2, "这个不能吃七，也不能吃六。", "http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/b64107fc02f1df02716260a70445472f8f31fb544f86a605210bef88d00749ae.jpg"),
            createDefaultRecommendation(2L, "罗波杆炒汇哥肉", 2, "汇集罗波杆全身精华，附带猪肉的清香。", "http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/6d45774b5cc0a6b25773ba5b400332dce8ca38a2471d52555bd343384f6d0e5e.jpg"),
            createDefaultRecommendation(3L, "麻又爽花椒机", 2, "又麻又辣，好七到不得了。", "http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/dd3d4e44da69688f72ea0851979fcfd6fd3bdf7ee205db87fa2536b248d7152a.jpg")
        );
    }

    /**
     * 创建默认精选菜系VO
     */
    private AppSelectedCuisineRespVO createDefaultCuisine(Long id, Integer cuisine, String name, String img) {
        AppSelectedCuisineRespVO cuisineVO = new AppSelectedCuisineRespVO();
        cuisineVO.setId(id);
        cuisineVO.setCuisine(cuisine);
        cuisineVO.setName(name);
        cuisineVO.setImg(img);
        return cuisineVO;
    }

    /**
     * 创建默认今日推荐VO
     */
    private AppRecommendationRespVO createDefaultRecommendation(Long id, String name, Integer cuisine, String prompt, String img) {
        AppRecommendationRespVO recommendationVO = new AppRecommendationRespVO();
        recommendationVO.setId(id);
        recommendationVO.setName(name);
        recommendationVO.setCuisine(cuisine);
        recommendationVO.setPrompt(prompt);
        recommendationVO.setImg(img);
        return recommendationVO;
    }

    /**
     * 从首页配置解析精选菜系
     */
    private AppSelectedCuisineRespVO parseSelectedCuisineFromConfig(HomepageConfigDO config) {
        Map<String, Object> configData = config.getConfigData();
        if (configData == null || configData.isEmpty()) {
            return null;
        }
        AppSelectedCuisineRespVO cuisineVO = new AppSelectedCuisineRespVO();
        cuisineVO.setId(config.getId());
        Object cuisineIdObj = configData.get("cuisineId");
        if (cuisineIdObj != null) {
            cuisineVO.setCuisine(Integer.valueOf(cuisineIdObj.toString()));
        }
        Object nameObj = configData.get("name");
        if (nameObj != null) {
            cuisineVO.setName(nameObj.toString());
        }
        Object imgObj = configData.get("img");
        if (imgObj != null) {
            cuisineVO.setImg(imgObj.toString());
        } else {
            cuisineVO.setImg(getDefaultCategoryImage());
        }
        return cuisineVO;
    }

    /**
     * 从配置数据中解析图片URL
     */
    private String parseImageUrlFromConfig(Map<String, Object> configData) {
        if (configData == null || configData.isEmpty()) {
            return null;
        }

        try {
            // 检查是否有images数组
            Object imagesObj = configData.get("images");
            if (imagesObj instanceof List) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> images = (List<Map<String, Object>>) imagesObj;
                if (!images.isEmpty()) {
                    Map<String, Object> firstImage = images.get(0);
                    if (firstImage != null && firstImage.get("url") != null) {
                        return firstImage.get("url").toString();
                    }
                }
            }

            // 检查是否有直接的url字段
            Object urlObj = configData.get("url");
            if (urlObj != null) {
                return urlObj.toString();
            }

            // 检查是否有imageUrl字段
            Object imageUrlObj = configData.get("imageUrl");
            if (imageUrlObj != null) {
                return imageUrlObj.toString();
            }

        } catch (Exception e) {
            log.warn("解析轮播图配置失败", e);
        }

        return null;
    }

    /**
     * 获取默认轮播图列表
     */
    private List<String> getDefaultCarouselImages() {
        return List.of(
            "http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/b64107fc02f1df02716260a70445472f8f31fb544f86a605210bef88d00749ae.jpg",
            "http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/6d45774b5cc0a6b25773ba5b400332dce8ca38a2471d52555bd343384f6d0e5e.jpg",
            "http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/dd3d4e44da69688f72ea0851979fcfd6fd3bdf7ee205db87fa2536b248d7152a.jpg"
        );
    }
}
