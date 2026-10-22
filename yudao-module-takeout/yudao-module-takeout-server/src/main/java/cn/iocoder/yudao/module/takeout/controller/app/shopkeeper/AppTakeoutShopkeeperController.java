package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper;

import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.config.vo.HomepageConfigPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.config.vo.HomepageConfigRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.config.vo.HomepageConfigSaveReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.config.vo.TakeoutConfigSaveReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.coupon.vo.CouponTemplatePageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.coupon.vo.CouponTemplateRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.coupon.vo.CouponTemplateSaveReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.lottery.vo.LotteryActivityRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.lottery.vo.LotteryActivitySaveReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.weekmenu.vo.WeekMenuRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.weekmenu.vo.WeekMenuSaveReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.album.AlbumConvert;
import cn.iocoder.yudao.module.takeout.controller.app.album.vo.AppAlbumRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.album.vo.AppAlbumSubmitReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.config.vo.AppCarouselRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo.*;
import cn.iocoder.yudao.module.takeout.dal.dataobject.announcement.MerchantAnnouncementDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.config.HomepageConfigDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.coupon.CouponTemplateDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.cuisine.CuisineCategoryDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.deliverypoint.DeliveryPointDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.ingredient.IngredientDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lottery.LotteryActivityDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantCuisineDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.weekmenu.WeekMenuDO;
import cn.iocoder.yudao.module.takeout.service.announcement.MerchantAnnouncementService;
import cn.iocoder.yudao.module.takeout.service.config.HomepageConfigService;
import cn.iocoder.yudao.module.takeout.service.config.TakeoutConfigService;
import cn.iocoder.yudao.module.takeout.service.coupon.CouponTemplateService;
import cn.iocoder.yudao.module.takeout.service.cuisine.CuisineCategoryService;
import cn.iocoder.yudao.module.takeout.service.deliverypoint.DeliveryPointService;
import cn.iocoder.yudao.module.takeout.service.dish.DishService;
import cn.iocoder.yudao.module.takeout.controller.app.lunchbox.vo.AppLunchBoxRespVO;
import cn.iocoder.yudao.module.takeout.service.ingredient.IngredientAlbumService;
import cn.iocoder.yudao.module.takeout.service.ingredient.IngredientService;
import cn.iocoder.yudao.module.takeout.service.lottery.LotteryActivityService;
import cn.iocoder.yudao.module.takeout.service.lunchbox.LunchBoxService;
import cn.iocoder.yudao.module.takeout.service.shopenv.ShopEnvAlbumService;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantCuisineService;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import cn.iocoder.yudao.module.takeout.service.weekmenu.WeekMenuService;
import cn.iocoder.yudao.module.takeout.util.TakeoutCarouselConfigUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.MERCHANT_NOT_OWNER;

/**
 * 用户 App - 店主管理
 *
 * @author 芋道源码
 */
@Tag(name = "用户 App - 店主管理")
@RestController
@RequestMapping("/takeout/shopkeeper")
@Validated
@Slf4j
public class AppTakeoutShopkeeperController {

    @Resource
    private MerchantService merchantService;

    @Resource
    private DishService dishService;

    @Resource
    private DeliveryPointService deliveryPointService;

    @Resource
    private MerchantAnnouncementService merchantAnnouncementService;

    @Resource
    private IngredientService ingredientService;

    @Resource
    private IngredientAlbumService ingredientAlbumService;

    @Resource
    private ShopEnvAlbumService shopEnvAlbumService;

    @Resource
    private LunchBoxService lunchBoxService;

    @Resource
    private MerchantCuisineService merchantCuisineService;

    @Resource
    private CuisineCategoryService cuisineCategoryService;

    @Resource
    private cn.iocoder.yudao.module.takeout.service.merchant.MerchantDisplayImageService merchantDisplayImageService;

    @Resource
    private cn.iocoder.yudao.module.takeout.service.order.OrderService orderService;

    @Resource
    private TakeoutConfigService takeoutConfigService;

    @Resource
    private HomepageConfigService homepageConfigService;

    @Resource
    private WeekMenuService weekMenuService;

    @Resource
    private LotteryActivityService lotteryActivityService;

    @Resource
    private CouponTemplateService couponTemplateService;

    // ==================== 店主注册与信息管理 ====================

    @PostMapping("/register")
    @Operation(summary = "店主注册")
    public CommonResult<Long> registerShopkeeper(@Valid @RequestBody AppShopkeeperRegisterReqVO registerReqVO) {
        // TODO: 添加店主资质审核逻辑
        Long userId = getLoginUserId();
        registerReqVO.setOwnerUserId(userId);
        
        Long merchantId = merchantService.createMerchant(
                BeanUtils.toBean(registerReqVO, cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantSaveReqVO.class));
        
        return success(merchantId);
    }

    @PutMapping("/info")
    @Operation(summary = "更新店铺信息")
    public CommonResult<Boolean> updateShopInfo(@Valid @RequestBody AppShopkeeperUpdateReqVO updateReqVO) {
        Long userId = getLoginUserId();
        
        // 验证店铺归属
        validateShopOwnership(updateReqVO.getId(), userId);

        MerchantDO existing = merchantService.getMerchant(updateReqVO.getId());
        cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantSaveReqVO saveReqVO =
                BeanUtils.toBean(updateReqVO, cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantSaveReqVO.class);
        // MerchantSaveReqVO 对 licenseUrl/businessStatus 有强制校验，未传时沿用原值
        if (existing != null) {
            if (saveReqVO.getLicenseUrl() == null || saveReqVO.getLicenseUrl().isBlank()) {
                saveReqVO.setLicenseUrl(existing.getLicenseUrl());
            }
            if (saveReqVO.getBusinessStatus() == null) {
                saveReqVO.setBusinessStatus(existing.getBusinessStatus());
            }
        }
        merchantService.updateMerchant(saveReqVO);
        
        return success(true);
    }

    @GetMapping("/info")
    @Operation(summary = "获取店铺信息")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    public CommonResult<AppShopkeeperInfoRespVO> getShopInfo(@RequestParam("merchantId") Long merchantId) {
        Long userId = getLoginUserId();
        
        // 验证店铺归属
        validateShopOwnership(merchantId, userId);
        
        MerchantDO merchant = merchantService.getMerchant(merchantId);
        return success(BeanUtils.toBean(merchant, AppShopkeeperInfoRespVO.class));
    }

    @GetMapping("/my-shops")
    @Operation(summary = "获取我的店铺列表")
    public CommonResult<List<AppShopkeeperInfoRespVO>> getMyShops() {
        Long userId = getLoginUserId();
        List<MerchantDO> merchantList = merchantService.getMerchantsByOwnerUserId(userId);
        return success(BeanUtils.toBean(merchantList, AppShopkeeperInfoRespVO.class));
    }

    // ==================== 菜品管理 ====================

    @PostMapping("/dish/create")
    @Operation(summary = "创建菜品")
    public CommonResult<Long> createDish(@Valid @RequestBody AppShopkeeperDishCreateReqVO createReqVO) {
        Long userId = getLoginUserId();
        
        // 验证店铺归属
        validateShopOwnership(createReqVO.getMerchantId(), userId);
        
        cn.iocoder.yudao.module.takeout.controller.admin.dish.vo.DishSaveReqVO saveReqVO =
                BeanUtils.toBean(createReqVO, cn.iocoder.yudao.module.takeout.controller.admin.dish.vo.DishSaveReqVO.class);
        if (saveReqVO.getStatus() == null) {
            saveReqVO.setStatus(1); // 店主创建默认上架
        }
        Long dishId = dishService.createDish(saveReqVO);
        return success(dishId);
    }

    @PutMapping("/dish/update")
    @Operation(summary = "更新菜品")
    public CommonResult<Boolean> updateDish(@Valid @RequestBody AppShopkeeperDishUpdateReqVO updateReqVO) {
        Long userId = getLoginUserId();
        
        // 获取菜品信息验证店铺归属
        DishDO dish = dishService.getDish(updateReqVO.getId());
        if (dish != null) {
            validateShopOwnership(dish.getMerchantId(), userId);
        }
        
        dishService.updateDish(
                BeanUtils.toBean(updateReqVO, cn.iocoder.yudao.module.takeout.controller.admin.dish.vo.DishSaveReqVO.class));
        
        return success(true);
    }

    @DeleteMapping("/dish/delete")
    @Operation(summary = "删除菜品")
    @Parameter(name = "id", description = "菜品ID", required = true)
    public CommonResult<Boolean> deleteDish(@RequestParam("id") Long id) {
        Long userId = getLoginUserId();
        
        // 获取菜品信息验证店铺归属
        DishDO dish = dishService.getDish(id);
        if (dish != null) {
            validateShopOwnership(dish.getMerchantId(), userId);
        }
        
        dishService.deleteDish(id);
        return success(true);
    }

    @GetMapping("/dish/list")
    @Operation(summary = "获取菜品列表（未登录只返回已上架）")
    @PermitAll
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    @Parameter(name = "lunchBoxId", description = "餐盒ID（可选，按盒筛选）")
    public CommonResult<List<AppShopkeeperDishRespVO>> getMyDishList(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam(value = "lunchBoxId", required = false) Long lunchBoxId) {
        Long userId = getLoginUserId();
        boolean owner = userId != null && tryValidateShopOwnership(merchantId, userId);

        List<DishDO> dishList;
        if (owner) {
            dishList = dishService.getManageDishListByMerchantIdAndLunchBoxId(merchantId, lunchBoxId);
        } else {
            // 非店主误调兼容：仅返回已上架菜品（与顾客端一致）
            dishList = (lunchBoxId != null
                    ? dishService.getDishListByMerchantIdAndLunchBoxId(merchantId, lunchBoxId)
                    : dishService.getDishListByMerchantId(merchantId))
                    .stream()
                    .filter(dish -> dish.getStatus() != null && dish.getStatus() == 1)
                    .toList();
        }
        return success(buildShopkeeperDishRespVOList(merchantId, dishList));
    }

    // ==================== 菜系管理 ====================

    @GetMapping("/merchant-cuisine/list")
    @Operation(summary = "获取商家菜系列表（店主管理）")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    public CommonResult<List<AppShopkeeperMerchantCuisineRespVO>> getMerchantCuisineList(
            @RequestParam("merchantId") Long merchantId) {
        Long userId = getLoginUserId();
        boolean owner = tryValidateShopOwnership(merchantId, userId);

        List<MerchantCuisineDO> list = owner
                ? merchantCuisineService.getMerchantCuisineManageListByMerchantId(merchantId)
                : merchantCuisineService.getMerchantCuisineListByMerchantId(merchantId);
        return success(list.stream().map(this::buildShopkeeperMerchantCuisineRespVO).toList());
    }

    @PostMapping("/merchant-cuisine/create")
    @Operation(summary = "创建商家菜系")
    public CommonResult<Long> createMerchantCuisine(
            @Valid @RequestBody AppShopkeeperMerchantCuisineCreateReqVO createReqVO) {
        Long userId = getLoginUserId();
        validateShopOwnership(createReqVO.getMerchantId(), userId);

        Long id = merchantCuisineService.createMerchantCuisine(
                BeanUtils.toBean(createReqVO, cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantCuisineSaveReqVO.class));
        return success(id);
    }

    @PutMapping("/merchant-cuisine/update")
    @Operation(summary = "更新商家菜系")
    public CommonResult<Boolean> updateMerchantCuisine(
            @Valid @RequestBody AppShopkeeperMerchantCuisineUpdateReqVO updateReqVO) {
        Long userId = getLoginUserId();
        MerchantCuisineDO merchantCuisine = merchantCuisineService.getMerchantCuisine(updateReqVO.getId());
        if (merchantCuisine != null) {
            validateShopOwnership(merchantCuisine.getMerchantId(), userId);
        }

        merchantCuisineService.updateMerchantCuisine(
                BeanUtils.toBean(updateReqVO, cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantCuisineSaveReqVO.class));
        return success(true);
    }

    @DeleteMapping("/merchant-cuisine/delete")
    @Operation(summary = "删除商家菜系")
    @Parameter(name = "id", description = "商家菜系ID", required = true)
    public CommonResult<Boolean> deleteMerchantCuisine(@RequestParam("id") Long id) {
        Long userId = getLoginUserId();
        MerchantCuisineDO merchantCuisine = merchantCuisineService.getMerchantCuisine(id);
        if (merchantCuisine != null) {
            validateShopOwnership(merchantCuisine.getMerchantId(), userId);
        }

        merchantCuisineService.deleteMerchantCuisine(id);
        return success(true);
    }

    // ==================== 取餐地址管理 ====================

    @PostMapping("/delivery-point/create")
    @Operation(summary = "创建取餐地址")
    public CommonResult<Long> createDeliveryPoint(@Valid @RequestBody AppShopkeeperDeliveryPointCreateReqVO createReqVO) {
        Long userId = getLoginUserId();
        
        // 验证店铺归属
        validateShopOwnership(createReqVO.getMerchantId(), userId);
        
        Long deliveryPointId = deliveryPointService.createDeliveryPoint(
                BeanUtils.toBean(createReqVO, cn.iocoder.yudao.module.takeout.controller.admin.deliverypoint.vo.DeliveryPointSaveReqVO.class));
        
        return success(deliveryPointId);
    }

    @PutMapping("/delivery-point/update")
    @Operation(summary = "更新取餐地址")
    public CommonResult<Boolean> updateDeliveryPoint(@Valid @RequestBody AppShopkeeperDeliveryPointUpdateReqVO updateReqVO) {
        Long userId = getLoginUserId();
        
        // 获取取餐点信息验证店铺归属
        DeliveryPointDO deliveryPoint = deliveryPointService.getDeliveryPoint(updateReqVO.getId());
        if (deliveryPoint != null) {
            validateShopOwnership(deliveryPoint.getMerchantId(), userId);
        }
        
        deliveryPointService.updateDeliveryPoint(
                BeanUtils.toBean(updateReqVO, cn.iocoder.yudao.module.takeout.controller.admin.deliverypoint.vo.DeliveryPointSaveReqVO.class));
        
        return success(true);
    }

    @DeleteMapping("/delivery-point/delete")
    @Operation(summary = "删除取餐地址")
    @Parameter(name = "id", description = "取餐点ID", required = true)
    public CommonResult<Boolean> deleteDeliveryPoint(@RequestParam("id") Long id) {
        Long userId = getLoginUserId();
        
        // 获取取餐点信息验证店铺归属
        DeliveryPointDO deliveryPoint = deliveryPointService.getDeliveryPoint(id);
        if (deliveryPoint != null) {
            validateShopOwnership(deliveryPoint.getMerchantId(), userId);
        }
        
        deliveryPointService.deleteDeliveryPoint(id);
        return success(true);
    }

    @GetMapping("/delivery-point/list")
    @Operation(summary = "获取我的取餐地址列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    public CommonResult<List<AppShopkeeperDeliveryPointRespVO>> getMyDeliveryPointList(@RequestParam("merchantId") Long merchantId) {
        Long userId = getLoginUserId();
        
        // 验证店铺归属
        validateShopOwnership(merchantId, userId);
        
        List<DeliveryPointDO> deliveryPointList = deliveryPointService.getDeliveryPointListByMerchantId(merchantId);
        List<AppShopkeeperDeliveryPointRespVO> respList = BeanUtils.toBean(deliveryPointList, AppShopkeeperDeliveryPointRespVO.class);
        for (AppShopkeeperDeliveryPointRespVO vo : respList) {
            vo.setImg(vo.getSceneImages());
        }
        return success(respList);
    }

    // ==================== 公告管理 ====================

    @PostMapping("/announcement/create")
    @Operation(summary = "发布店铺公告")
    public CommonResult<Long> createAnnouncement(@Valid @RequestBody AppShopkeeperAnnouncementCreateReqVO createReqVO) {
        Long userId = getLoginUserId();
        
        // 验证店铺归属
        validateShopOwnership(createReqVO.getMerchantId(), userId);
        
        Long announcementId = merchantAnnouncementService.createMerchantAnnouncement(
                BeanUtils.toBean(createReqVO, cn.iocoder.yudao.module.takeout.controller.admin.announcement.vo.MerchantAnnouncementSaveReqVO.class));
        
        return success(announcementId);
    }

    @PutMapping("/announcement/update")
    @Operation(summary = "更新店铺公告")
    public CommonResult<Boolean> updateAnnouncement(@Valid @RequestBody AppShopkeeperAnnouncementUpdateReqVO updateReqVO) {
        Long userId = getLoginUserId();
        
        // 获取公告信息验证店铺归属
        MerchantAnnouncementDO announcement = merchantAnnouncementService.getMerchantAnnouncement(updateReqVO.getId());
        if (announcement != null) {
            validateShopOwnership(announcement.getMerchantId(), userId);
        }
        
        merchantAnnouncementService.updateMerchantAnnouncement(
                BeanUtils.toBean(updateReqVO, cn.iocoder.yudao.module.takeout.controller.admin.announcement.vo.MerchantAnnouncementSaveReqVO.class));
        
        return success(true);
    }

    @DeleteMapping("/announcement/delete")
    @Operation(summary = "删除店铺公告")
    @Parameter(name = "id", description = "公告ID", required = true)
    public CommonResult<Boolean> deleteAnnouncement(@RequestParam("id") Long id) {
        Long userId = getLoginUserId();
        
        // 获取公告信息验证店铺归属
        MerchantAnnouncementDO announcement = merchantAnnouncementService.getMerchantAnnouncement(id);
        if (announcement != null) {
            validateShopOwnership(announcement.getMerchantId(), userId);
        }
        
        merchantAnnouncementService.deleteMerchantAnnouncement(id);
        return success(true);
    }

    @GetMapping("/announcement/list")
    @Operation(summary = "获取我的店铺公告列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    public CommonResult<List<AppShopkeeperAnnouncementRespVO>> getMyAnnouncementList(@RequestParam("merchantId") Long merchantId) {
        Long userId = getLoginUserId();
        
        // 验证店铺归属
        validateShopOwnership(merchantId, userId);
        
        List<MerchantAnnouncementDO> announcementList = merchantAnnouncementService.getMerchantAnnouncementListByMerchantId(merchantId);
        return success(BeanUtils.toBean(announcementList, AppShopkeeperAnnouncementRespVO.class));
    }

    // ==================== 餐盒管理 ====================

    @GetMapping("/lunch-box/list")
    @Operation(summary = "获取我的餐盒列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    public CommonResult<List<AppLunchBoxRespVO>> getMyLunchBoxList(@RequestParam("merchantId") Long merchantId) {
        validateShopOwnership(merchantId, getLoginUserId());
        return success(BeanUtils.toBean(lunchBoxService.getListByMerchantId(merchantId), AppLunchBoxRespVO.class));
    }

    @PostMapping("/lunch-box/create")
    @Operation(summary = "创建餐盒（可选复制菜单）")
    public CommonResult<Long> createLunchBox(@Valid @RequestBody AppShopkeeperLunchBoxSaveReqVO createReqVO) {
        validateShopOwnership(createReqVO.getMerchantId(), getLoginUserId());
        return success(lunchBoxService.createLunchBox(createReqVO));
    }

    @PutMapping("/lunch-box/update")
    @Operation(summary = "更新餐盒")
    public CommonResult<Boolean> updateLunchBox(@Valid @RequestBody AppShopkeeperLunchBoxSaveReqVO updateReqVO) {
        validateShopOwnership(updateReqVO.getMerchantId(), getLoginUserId());
        lunchBoxService.updateLunchBox(updateReqVO);
        return success(true);
    }

    @PutMapping("/lunch-box/update-status")
    @Operation(summary = "更新餐盒状态")
    public CommonResult<Boolean> updateLunchBoxStatus(@Valid @RequestBody AppShopkeeperLunchBoxUpdateStatusReqVO reqVO) {
        var box = lunchBoxService.getLunchBox(reqVO.getId());
        if (box != null) {
            validateShopOwnership(box.getMerchantId(), getLoginUserId());
        }
        lunchBoxService.updateLunchBoxStatus(reqVO.getId(), reqVO.getStatus());
        return success(true);
    }

    @DeleteMapping("/lunch-box/delete")
    @Operation(summary = "删除餐盒")
    @Parameter(name = "id", description = "餐盒ID", required = true)
    public CommonResult<Boolean> deleteLunchBox(@RequestParam("id") Long id) {
        var box = lunchBoxService.getLunchBox(id);
        if (box != null) {
            validateShopOwnership(box.getMerchantId(), getLoginUserId());
        }
        lunchBoxService.deleteLunchBox(id);
        return success(true);
    }

    // ==================== 每日食材相册（最新快照） ====================

    @PostMapping("/ingredient-album/submit")
    @Operation(summary = "提交每日食材快照（每次插入新记录）")
    public CommonResult<Long> submitIngredientAlbum(@Valid @RequestBody AppAlbumSubmitReqVO reqVO) {
        Long userId = getLoginUserId();
        validateShopOwnership(reqVO.getMerchantId(), userId);
        return success(ingredientAlbumService.submit(reqVO.getMerchantId(), reqVO.getTitle(), reqVO.getImg()));
    }

    @GetMapping("/ingredient-album/latest")
    @Operation(summary = "获取最新每日食材快照")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    public CommonResult<AppAlbumRespVO> getIngredientAlbumLatest(@RequestParam("merchantId") Long merchantId) {
        // 相册为顾客可见内容；允许已登录非店主只读，避免首页误调 shopkeeper 路径时报权限错误
        return success(AlbumConvert.fromIngredient(ingredientAlbumService.getLatest(merchantId)));
    }

    // ==================== 店铺环境相册（最新快照） ====================

    @PostMapping("/shop-env-album/submit")
    @Operation(summary = "提交店铺环境快照（每次插入新记录）")
    public CommonResult<Long> submitShopEnvAlbum(@Valid @RequestBody AppAlbumSubmitReqVO reqVO) {
        Long userId = getLoginUserId();
        validateShopOwnership(reqVO.getMerchantId(), userId);
        return success(shopEnvAlbumService.submit(reqVO.getMerchantId(), reqVO.getTitle(), reqVO.getImg()));
    }

    @GetMapping("/shop-env-album/latest")
    @Operation(summary = "获取最新店铺环境快照")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    public CommonResult<AppAlbumRespVO> getShopEnvAlbumLatest(@RequestParam("merchantId") Long merchantId) {
        return success(AlbumConvert.fromShopEnv(shopEnvAlbumService.getLatest(merchantId)));
    }

    // ==================== 每日食材管理（已废弃，请用 ingredient-album） ====================

    @Deprecated
    @PostMapping("/ingredient/create")
    @Operation(summary = "新增每日食材（已废弃）", deprecated = true)
    public CommonResult<Long> createIngredient(@Valid @RequestBody AppShopkeeperIngredientCreateReqVO createReqVO) {
        Long userId = getLoginUserId();
        validateShopOwnership(createReqVO.getMerchantId(), userId);

        if (createReqVO.getStatus() == null) {
            createReqVO.setStatus(1);
        }
        Long id = ingredientService.createIngredient(
                BeanUtils.toBean(createReqVO, cn.iocoder.yudao.module.takeout.controller.admin.ingredient.vo.IngredientSaveReqVO.class));
        return success(id);
    }

    @Deprecated
    @PutMapping("/ingredient/update")
    @Operation(summary = "更新每日食材（已废弃）", deprecated = true)
    public CommonResult<Boolean> updateIngredient(@Valid @RequestBody AppShopkeeperIngredientUpdateReqVO updateReqVO) {
        Long userId = getLoginUserId();
        IngredientDO ingredient = ingredientService.getIngredient(updateReqVO.getId());
        if (ingredient != null) {
            validateShopOwnership(ingredient.getMerchantId(), userId);
        }
        ingredientService.updateIngredient(
                BeanUtils.toBean(updateReqVO, cn.iocoder.yudao.module.takeout.controller.admin.ingredient.vo.IngredientSaveReqVO.class));
        return success(true);
    }

    @Deprecated
    @DeleteMapping("/ingredient/delete")
    @Operation(summary = "删除每日食材（已废弃）", deprecated = true)
    @Parameter(name = "id", description = "食材ID", required = true)
    public CommonResult<Boolean> deleteIngredient(@RequestParam("id") Long id) {
        Long userId = getLoginUserId();
        IngredientDO ingredient = ingredientService.getIngredient(id);
        if (ingredient != null) {
            validateShopOwnership(ingredient.getMerchantId(), userId);
        }
        ingredientService.deleteIngredient(id);
        return success(true);
    }

    @Deprecated
    @GetMapping("/ingredient/list")
    @Operation(summary = "获取我的每日食材列表（已废弃）", deprecated = true)
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    public CommonResult<List<AppShopkeeperIngredientRespVO>> getMyIngredientList(@RequestParam("merchantId") Long merchantId) {
        Long userId = getLoginUserId();
        validateShopOwnership(merchantId, userId);
        List<IngredientDO> list = ingredientService.getIngredientListByMerchantId(merchantId);
        return success(BeanUtils.toBean(list, AppShopkeeperIngredientRespVO.class));
    }

    // ==================== 营业管理 ====================

    @PostMapping("/business/toggle")
    @Operation(summary = "切换营业状态")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    @Parameter(name = "status", description = "营业状态（1营业/0歇业）", required = true)
    public CommonResult<Boolean> toggleBusinessStatus(@RequestParam("merchantId") Long merchantId, 
                                                     @RequestParam("status") Integer status) {
        Long userId = getLoginUserId();
        
        // 验证店铺归属
        validateShopOwnership(merchantId, userId);
        
        // 更新营业状态
        merchantService.updateBusinessStatus(merchantId, status);
        
        return success(true);
    }

    // ==================== 关于我们 / 隐私 / 点餐须知 ====================

    @GetMapping("/shop-text/get")
    @Operation(summary = "获取店铺文案（关于我们/隐私/点餐须知）")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    @Parameter(name = "configKey", description = "about_us / privacy / ordering_tips", required = true)
    public CommonResult<String> getShopText(@RequestParam("merchantId") Long merchantId,
                                            @RequestParam("configKey") String configKey) {
        Long userId = getLoginUserId();
        validateShopOwnership(merchantId, userId);
        validateShopTextKey(configKey);
        String content = takeoutConfigService.getConfigValue(merchantId, configKey);
        return success(content != null ? content : "");
    }

    @PutMapping("/shop-text/save")
    @Operation(summary = "保存店铺文案（关于我们/隐私/点餐须知）")
    public CommonResult<Boolean> saveShopText(@Valid @RequestBody AppShopkeeperShopTextSaveReqVO reqVO) {
        Long userId = getLoginUserId();
        validateShopOwnership(reqVO.getMerchantId(), userId);
        validateShopTextKey(reqVO.getConfigKey());

        TakeoutConfigSaveReqVO configReqVO = new TakeoutConfigSaveReqVO();
        configReqVO.setMerchantId(reqVO.getMerchantId());
        configReqVO.setConfigKey(reqVO.getConfigKey());
        configReqVO.setConfigValue(reqVO.getContent() != null ? reqVO.getContent() : "");
        configReqVO.setType(98);
        configReqVO.setStatus(1);
        takeoutConfigService.saveTakeoutConfigByKey(configReqVO);
        return success(true);
    }

    private void validateShopTextKey(String configKey) {
        if (!"about_us".equals(configKey) && !"privacy".equals(configKey) && !"ordering_tips".equals(configKey)) {
            throw new IllegalArgumentException("不支持的配置键，仅允许 about_us / privacy / ordering_tips");
        }
    }

    // ==================== 首页轮播图管理 ====================

    @GetMapping("/carousel/list")
    @Operation(summary = "获取店铺首页轮播图")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    public CommonResult<List<AppCarouselRespVO>> getCarouselList(@RequestParam("merchantId") Long merchantId) {
        Long userId = getLoginUserId();
        validateShopOwnership(merchantId, userId);

        String configValue = takeoutConfigService.getConfigValue(merchantId, "carousel");
        return success(TakeoutCarouselConfigUtils.parse(configValue));
    }

    @PutMapping("/carousel/save")
    @Operation(summary = "保存店铺首页轮播图")
    public CommonResult<Boolean> saveCarousel(@Valid @RequestBody AppShopkeeperCarouselSaveReqVO saveReqVO) {
        Long userId = getLoginUserId();
        validateShopOwnership(saveReqVO.getMerchantId(), userId);

        TakeoutConfigSaveReqVO configReqVO = new TakeoutConfigSaveReqVO();
        configReqVO.setMerchantId(saveReqVO.getMerchantId());
        configReqVO.setConfigKey("carousel");
        configReqVO.setConfigValue(TakeoutCarouselConfigUtils.stringify(saveReqVO.getSlides()));
        configReqVO.setType(99);
        configReqVO.setStatus(1);
        takeoutConfigService.saveTakeoutConfigByKey(configReqVO);
        return success(true);
    }

    // ==================== 店铺展示图片管理 ====================

    @PostMapping("/display-images/update")
    @Operation(summary = "批量更新营业执照图片（店铺环境请用 shop-env-album）")
    public CommonResult<Boolean> updateDisplayImages(@Valid @RequestBody AppShopkeeperDisplayImageReqVO reqVO) {
        Long userId = getLoginUserId();
        
        // 验证店铺归属
        validateShopOwnership(reqVO.getMerchantId(), userId);
        
        // 仅维护营业执照（image_type=1）
        merchantDisplayImageService.batchUpdateDisplayImages(reqVO.getMerchantId(), reqVO.getImageUrls());
        
        return success(true);
    }

    @GetMapping("/display-images/list")
    @Operation(summary = "获取营业执照图片列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    public CommonResult<List<AppShopkeeperDisplayImageRespVO>> getDisplayImages(@RequestParam("merchantId") Long merchantId) {
        Long userId = getLoginUserId();
        
        // 验证店铺归属
        validateShopOwnership(merchantId, userId);
        
        List<cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantDisplayImageDO> displayImages = 
                merchantDisplayImageService.getDisplayImageListByMerchantId(merchantId);
        
        return success(cn.iocoder.yudao.framework.common.util.object.BeanUtils.toBean(displayImages, AppShopkeeperDisplayImageRespVO.class));
    }

    @DeleteMapping("/display-images/delete")
    @Operation(summary = "删除店铺展示图片")
    @Parameter(name = "id", description = "图片ID", required = true)
    public CommonResult<Boolean> deleteDisplayImage(@RequestParam("id") Long id) {
        Long userId = getLoginUserId();
        
        // 获取图片信息验证店铺归属
        cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantDisplayImageDO displayImage = 
                merchantDisplayImageService.getDisplayImage(id);
        if (displayImage != null) {
            validateShopOwnership(displayImage.getMerchantId(), userId);
        }
        
        merchantDisplayImageService.deleteDisplayImage(id);
        return success(true);
    }

    // ==================== 首页精选（菜系/推荐） ====================

    @GetMapping("/homepage-config/list")
    @Operation(summary = "获取首页精选配置列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    @Parameter(name = "configType", description = "配置类型（2精选菜系/3推荐商品，空=全部）")
    public CommonResult<List<HomepageConfigRespVO>> getHomepageConfigList(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam(value = "configType", required = false) Integer configType) {
        Long userId = getLoginUserId();
        validateShopOwnership(merchantId, userId);

        HomepageConfigPageReqVO pageReqVO = new HomepageConfigPageReqVO();
        pageReqVO.setMerchantId(merchantId);
        pageReqVO.setConfigType(configType);
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        PageResult<HomepageConfigDO> pageResult = homepageConfigService.getHomepageConfigPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult.getList(), HomepageConfigRespVO.class));
    }

    @PostMapping("/homepage-config/create")
    @Operation(summary = "新增首页精选配置")
    public CommonResult<Long> createHomepageConfig(@Valid @RequestBody HomepageConfigSaveReqVO createReqVO) {
        Long userId = getLoginUserId();
        validateShopOwnership(createReqVO.getMerchantId(), userId);
        // 店主只维护精选菜系/推荐商品（轮播走 carousel 接口）
        if (createReqVO.getConfigType() == null || createReqVO.getConfigType() < 2 || createReqVO.getConfigType() > 3) {
            throw new IllegalArgumentException("店主仅可配置精选菜系(2)或推荐商品(3)");
        }
        return success(homepageConfigService.createHomepageConfig(createReqVO));
    }

    @PutMapping("/homepage-config/update")
    @Operation(summary = "更新首页精选配置")
    public CommonResult<Boolean> updateHomepageConfig(@Valid @RequestBody HomepageConfigSaveReqVO updateReqVO) {
        Long userId = getLoginUserId();
        HomepageConfigDO config = homepageConfigService.getHomepageConfig(updateReqVO.getId());
        if (config != null) {
            validateShopOwnership(config.getMerchantId(), userId);
        }
        if (updateReqVO.getConfigType() == null || updateReqVO.getConfigType() < 2 || updateReqVO.getConfigType() > 3) {
            throw new IllegalArgumentException("店主仅可配置精选菜系(2)或推荐商品(3)");
        }
        homepageConfigService.updateHomepageConfig(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/homepage-config/delete")
    @Operation(summary = "删除首页精选配置")
    @Parameter(name = "id", description = "配置ID", required = true)
    public CommonResult<Boolean> deleteHomepageConfig(@RequestParam("id") Long id) {
        Long userId = getLoginUserId();
        HomepageConfigDO config = homepageConfigService.getHomepageConfig(id);
        if (config != null) {
            validateShopOwnership(config.getMerchantId(), userId);
        }
        homepageConfigService.deleteHomepageConfig(id);
        return success(true);
    }

    @PutMapping("/homepage-config/update-status")
    @Operation(summary = "更新首页精选配置状态")
    public CommonResult<Boolean> updateHomepageConfigStatus(@RequestParam("id") Long id,
                                                            @RequestParam("status") Integer status) {
        Long userId = getLoginUserId();
        HomepageConfigDO config = homepageConfigService.getHomepageConfig(id);
        if (config != null) {
            validateShopOwnership(config.getMerchantId(), userId);
        }
        homepageConfigService.updateConfigStatus(id, status);
        return success(true);
    }

    // ==================== 周菜谱 ====================

    @GetMapping("/week-menu/list")
    @Operation(summary = "获取周菜谱列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    public CommonResult<List<WeekMenuRespVO>> getWeekMenuList(@RequestParam("merchantId") Long merchantId) {
        Long userId = getLoginUserId();
        validateShopOwnership(merchantId, userId);
        return success(weekMenuService.getWeekMenuRespListByMerchantId(merchantId));
    }

    @PutMapping("/week-menu/save")
    @Operation(summary = "保存周菜谱（按星期 upsert）")
    public CommonResult<Long> saveWeekMenu(@Valid @RequestBody WeekMenuSaveReqVO saveReqVO) {
        Long userId = getLoginUserId();
        validateShopOwnership(saveReqVO.getMerchantId(), userId);
        if (saveReqVO.getStatus() == null) {
            saveReqVO.setStatus(1);
        }
        return success(weekMenuService.saveWeekMenu(saveReqVO));
    }

    @DeleteMapping("/week-menu/delete")
    @Operation(summary = "删除周菜谱")
    @Parameter(name = "id", description = "周菜谱ID", required = true)
    public CommonResult<Boolean> deleteWeekMenu(@RequestParam("id") Long id) {
        Long userId = getLoginUserId();
        WeekMenuDO weekMenu = weekMenuService.getWeekMenu(id);
        if (weekMenu != null) {
            validateShopOwnership(weekMenu.getMerchantId(), userId);
        }
        weekMenuService.deleteWeekMenu(id);
        return success(true);
    }

    @PutMapping("/week-menu/update-status")
    @Operation(summary = "更新周菜谱状态")
    public CommonResult<Boolean> updateWeekMenuStatus(@RequestParam("id") Long id,
                                                      @RequestParam("status") Integer status) {
        Long userId = getLoginUserId();
        WeekMenuDO weekMenu = weekMenuService.getWeekMenu(id);
        if (weekMenu != null) {
            validateShopOwnership(weekMenu.getMerchantId(), userId);
        }
        weekMenuService.updateWeekMenuStatus(id, status);
        return success(true);
    }

    // ==================== 抽奖活动 ====================

    @GetMapping("/lottery/list")
    @Operation(summary = "获取店铺抽奖活动列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    public CommonResult<List<LotteryActivityRespVO>> getLotteryList(@RequestParam("merchantId") Long merchantId) {
        Long userId = getLoginUserId();
        validateShopOwnership(merchantId, userId);
        List<LotteryActivityDO> list = lotteryActivityService.getActivitiesByMerchantId(merchantId);
        return success(BeanUtils.toBean(list, LotteryActivityRespVO.class));
    }

    @GetMapping("/lottery/get")
    @Operation(summary = "获取抽奖活动详情")
    @Parameter(name = "id", description = "活动ID", required = true)
    public CommonResult<LotteryActivityRespVO> getLottery(@RequestParam("id") Long id) {
        Long userId = getLoginUserId();
        LotteryActivityDO activity = lotteryActivityService.getLotteryActivity(id);
        if (activity == null || activity.getMerchantId() == null) {
            throw new IllegalArgumentException("活动不存在或无权管理");
        }
        validateShopOwnership(activity.getMerchantId(), userId);
        return success(BeanUtils.toBean(activity, LotteryActivityRespVO.class));
    }

    @PostMapping("/lottery/create")
    @Operation(summary = "创建抽奖活动")
    public CommonResult<Long> createLottery(@Valid @RequestBody LotteryActivitySaveReqVO createReqVO) {
        Long userId = getLoginUserId();
        if (createReqVO.getMerchantId() == null) {
            throw new IllegalArgumentException("商家ID不能为空");
        }
        validateShopOwnership(createReqVO.getMerchantId(), userId);
        return success(lotteryActivityService.createLotteryActivity(createReqVO));
    }

    @PutMapping("/lottery/update")
    @Operation(summary = "更新抽奖活动")
    public CommonResult<Boolean> updateLottery(@Valid @RequestBody LotteryActivitySaveReqVO updateReqVO) {
        Long userId = getLoginUserId();
        LotteryActivityDO activity = lotteryActivityService.getLotteryActivity(updateReqVO.getId());
        if (activity == null || activity.getMerchantId() == null) {
            throw new IllegalArgumentException("活动不存在或无权管理");
        }
        validateShopOwnership(activity.getMerchantId(), userId);
        updateReqVO.setMerchantId(activity.getMerchantId());
        lotteryActivityService.updateLotteryActivity(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/lottery/delete")
    @Operation(summary = "删除抽奖活动")
    @Parameter(name = "id", description = "活动ID", required = true)
    public CommonResult<Boolean> deleteLottery(@RequestParam("id") Long id) {
        Long userId = getLoginUserId();
        LotteryActivityDO activity = lotteryActivityService.getLotteryActivity(id);
        if (activity == null || activity.getMerchantId() == null) {
            throw new IllegalArgumentException("活动不存在或无权管理");
        }
        validateShopOwnership(activity.getMerchantId(), userId);
        lotteryActivityService.deleteLotteryActivity(id);
        return success(true);
    }

    // ==================== 优惠券模板 ====================

    @GetMapping("/coupon-template/list")
    @Operation(summary = "获取优惠券模板列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    public CommonResult<List<CouponTemplateRespVO>> getCouponTemplateList(@RequestParam("merchantId") Long merchantId) {
        Long userId = getLoginUserId();
        validateShopOwnership(merchantId, userId);

        CouponTemplatePageReqVO pageReqVO = new CouponTemplatePageReqVO();
        pageReqVO.setMerchantId(merchantId);
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CouponTemplateDO> list = couponTemplateService.getCouponTemplatePage(pageReqVO).getList();
        return success(BeanUtils.toBean(list, CouponTemplateRespVO.class));
    }

    @GetMapping("/coupon-template/get")
    @Operation(summary = "获取优惠券模板详情")
    @Parameter(name = "id", description = "模板ID", required = true)
    public CommonResult<CouponTemplateRespVO> getCouponTemplate(@RequestParam("id") Long id) {
        Long userId = getLoginUserId();
        CouponTemplateDO template = couponTemplateService.getCouponTemplate(id);
        if (template != null) {
            validateShopOwnership(template.getMerchantId(), userId);
        }
        return success(BeanUtils.toBean(template, CouponTemplateRespVO.class));
    }

    @PostMapping("/coupon-template/create")
    @Operation(summary = "创建优惠券模板")
    public CommonResult<Long> createCouponTemplate(@Valid @RequestBody CouponTemplateSaveReqVO createReqVO) {
        Long userId = getLoginUserId();
        validateShopOwnership(createReqVO.getMerchantId(), userId);
        if (createReqVO.getStatus() == null) {
            createReqVO.setStatus(1);
        }
        return success(couponTemplateService.createCouponTemplate(createReqVO));
    }

    @PutMapping("/coupon-template/update")
    @Operation(summary = "更新优惠券模板")
    public CommonResult<Boolean> updateCouponTemplate(@Valid @RequestBody CouponTemplateSaveReqVO updateReqVO) {
        Long userId = getLoginUserId();
        CouponTemplateDO template = couponTemplateService.getCouponTemplate(updateReqVO.getId());
        if (template != null) {
            validateShopOwnership(template.getMerchantId(), userId);
            updateReqVO.setMerchantId(template.getMerchantId());
        }
        couponTemplateService.updateCouponTemplate(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/coupon-template/delete")
    @Operation(summary = "删除优惠券模板")
    @Parameter(name = "id", description = "模板ID", required = true)
    public CommonResult<Boolean> deleteCouponTemplate(@RequestParam("id") Long id) {
        Long userId = getLoginUserId();
        CouponTemplateDO template = couponTemplateService.getCouponTemplate(id);
        if (template != null) {
            validateShopOwnership(template.getMerchantId(), userId);
        }
        couponTemplateService.deleteCouponTemplate(id);
        return success(true);
    }

    @PutMapping("/coupon-template/update-status")
    @Operation(summary = "更新优惠券模板状态")
    public CommonResult<Boolean> updateCouponTemplateStatus(@RequestParam("id") Long id,
                                                            @RequestParam("status") Integer status) {
        Long userId = getLoginUserId();
        CouponTemplateDO template = couponTemplateService.getCouponTemplate(id);
        if (template != null) {
            validateShopOwnership(template.getMerchantId(), userId);
        }
        couponTemplateService.updateCouponTemplateStatus(id, status);
        return success(true);
    }

    // ==================== 取餐核销 ====================

    @GetMapping("/order/get-by-pickup-code")
    @Operation(summary = "店主按取餐码查询订单")
    public CommonResult<AppShopkeeperOrderPickupRespVO> getOrderByPickupCode(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam("pickupCode") String pickupCode) {
        Long userId = getLoginUserId();
        validateShopOwnership(merchantId, userId);
        OrderDO order = orderService.getOrderByMerchantPickupCode(merchantId, pickupCode);
        return success(convertShopkeeperPickupOrder(order));
    }

    @PutMapping("/order/pick-up-by-pickup-code")
    @Operation(summary = "店主按取餐码核销订单")
    public CommonResult<Boolean> pickUpOrderByPickupCode(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam("pickupCode") String pickupCode) {
        Long userId = getLoginUserId();
        validateShopOwnership(merchantId, userId);
        orderService.pickUpOrderByMerchantPickupCode(merchantId, pickupCode);
        return success(true);
    }

    // ==================== 私有方法 ====================

    private void validateShopOwnership(Long merchantId, Long userId) {
        merchantService.validateMerchantOwner(merchantId, userId);
    }

    /**
     * 店主校验：成功返回 true；非店主返回 false；其它异常继续抛出。
     */
    private boolean tryValidateShopOwnership(Long merchantId, Long userId) {
        try {
            validateShopOwnership(merchantId, userId);
            return true;
        } catch (ServiceException ex) {
            if (Objects.equals(ex.getCode(), MERCHANT_NOT_OWNER.getCode())) {
                return false;
            }
            throw ex;
        }
    }

    private List<AppShopkeeperDishRespVO> buildShopkeeperDishRespVOList(Long merchantId, List<DishDO> dishList) {
        if (dishList == null || dishList.isEmpty()) {
            return List.of();
        }
        Map<Long, String> cuisineNameMap = new HashMap<>();
        for (MerchantCuisineDO cuisine :
                merchantCuisineService.getMerchantCuisineManageListByMerchantId(merchantId)) {
            cuisineNameMap.put(cuisine.getId(), cuisine.getName());
        }
        return dishList.stream().map(dish -> {
            AppShopkeeperDishRespVO vo = BeanUtils.toBean(dish, AppShopkeeperDishRespVO.class);
            if (dish.getMerchantCuisineId() != null) {
                vo.setCuisineName(cuisineNameMap.get(dish.getMerchantCuisineId()));
            }
            return vo;
        }).toList();
    }

    private AppShopkeeperOrderPickupRespVO convertShopkeeperPickupOrder(OrderDO order) {
        if (order == null) {
            return null;
        }
        AppShopkeeperOrderPickupRespVO vo = BeanUtils.toBean(order, AppShopkeeperOrderPickupRespVO.class);
        vo.setStatusName(resolvePickupStatusName(order.getStatus()));
        if (order.getDeliveryPointId() != null) {
            DeliveryPointDO point = deliveryPointService.getDeliveryPoint(order.getDeliveryPointId());
            if (point != null) {
                vo.setDeliveryPointName(point.getPointName());
            }
        }
        if (vo.getPickupAddress() == null) {
            vo.setPickupAddress(order.getPickupAddress());
        }
        return vo;
    }

    private AppShopkeeperMerchantCuisineRespVO buildShopkeeperMerchantCuisineRespVO(MerchantCuisineDO merchantCuisine) {
        AppShopkeeperMerchantCuisineRespVO respVO = BeanUtils.toBean(merchantCuisine, AppShopkeeperMerchantCuisineRespVO.class);
        // 展示名优先用店主上传的 name，避免与平台预设菜系名混淆
        respVO.setCuisineName(merchantCuisine.getName());
        CuisineCategoryDO cuisineCategory = cuisineCategoryService.getCuisineCategory(merchantCuisine.getCuisineId());
        if (cuisineCategory != null) {
            respVO.setBaseCuisineName(cuisineCategory.getName());
        }
        return respVO;
    }

    private static String resolvePickupStatusName(Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case 0 -> "待支付";
            case 1 -> "已支付";
            case 2 -> "制作中";
            case 3 -> "待取餐";
            case 4 -> "已完成";
            case 5 -> "已取消";
            case 6 -> "超时未取";
            default -> "未知";
        };
    }
}
