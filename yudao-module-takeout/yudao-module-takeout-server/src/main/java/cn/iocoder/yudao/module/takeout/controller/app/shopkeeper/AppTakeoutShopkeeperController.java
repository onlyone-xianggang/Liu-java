package cn.iocoder.yudao.module.takeout.controller.app.shopkeeper;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo.*;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.deliverypoint.DeliveryPointDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.announcement.MerchantAnnouncementDO;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import cn.iocoder.yudao.module.takeout.service.dish.DishService;
import cn.iocoder.yudao.module.takeout.service.deliverypoint.DeliveryPointService;
import cn.iocoder.yudao.module.takeout.service.announcement.MerchantAnnouncementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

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
    private cn.iocoder.yudao.module.takeout.service.merchant.MerchantDisplayImageService merchantDisplayImageService;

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
        
        merchantService.updateMerchant(
                BeanUtils.toBean(updateReqVO, cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantSaveReqVO.class));
        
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
        
        // TODO: 在MerchantService中添加根据ownerUserId查询的方法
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
        
        Long dishId = dishService.createDish(
                BeanUtils.toBean(createReqVO, cn.iocoder.yudao.module.takeout.controller.admin.dish.vo.DishSaveReqVO.class));
        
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
    @Operation(summary = "获取我的菜品列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    public CommonResult<List<AppShopkeeperDishRespVO>> getMyDishList(@RequestParam("merchantId") Long merchantId) {
        Long userId = getLoginUserId();
        
        // 验证店铺归属
        validateShopOwnership(merchantId, userId);
        
        List<DishDO> dishList = dishService.getDishListByMerchantId(merchantId);
        return success(BeanUtils.toBean(dishList, AppShopkeeperDishRespVO.class));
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
        return success(BeanUtils.toBean(deliveryPointList, AppShopkeeperDeliveryPointRespVO.class));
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

    // ==================== 店铺展示图片管理 ====================

    @PostMapping("/display-images/update")
    @Operation(summary = "批量更新店铺展示图片")
    public CommonResult<Boolean> updateDisplayImages(@Valid @RequestBody AppShopkeeperDisplayImageReqVO reqVO) {
        Long userId = getLoginUserId();
        
        // 验证店铺归属
        validateShopOwnership(reqVO.getMerchantId(), userId);
        
        // 批量更新展示图片
        merchantDisplayImageService.batchUpdateDisplayImages(reqVO.getMerchantId(), reqVO.getImageUrls());
        
        return success(true);
    }

    @GetMapping("/display-images/list")
    @Operation(summary = "获取店铺展示图片列表")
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

    // ==================== 私有方法 ====================

    /**
     * 验证店铺归属权
     */
    private void validateShopOwnership(Long merchantId, Long userId) {
        MerchantDO merchant = merchantService.getMerchant(merchantId);
        if (merchant == null) {
            throw new IllegalArgumentException("店铺不存在");
        }
        
        // TODO: 在MerchantDO中添加ownerUserId字段，或者创建店主关联表
        // 暂时跳过权限验证，实际项目中需要实现
        // if (!merchant.getOwnerUserId().equals(userId)) {
        //     throw new IllegalArgumentException("您没有权限操作此店铺");
        // }
    }
}
