package cn.iocoder.yudao.module.takeout.controller.app.merchant;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.merchant.vo.AppMerchantDetailRespVO;
import cn.iocoder.yudao.module.takeout.controller.app.merchant.vo.AppMerchantListReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.merchant.vo.AppMerchantPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.merchant.vo.AppMerchantRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import cn.iocoder.yudao.module.takeout.service.media.MerchantMediaService;
import cn.iocoder.yudao.module.takeout.service.dish.DishService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import jakarta.annotation.security.PermitAll;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 App - 外卖商家")
@RestController
@RequestMapping("/takeout/merchant")
@Validated
@Slf4j
@PermitAll
public class AppTakeoutMerchantController {

    @Resource
    private MerchantService merchantService;

    @Resource
    private MerchantMediaService merchantMediaService;

    @Resource
    private DishService dishService;

    @GetMapping("/page")
    @Operation(summary = "获得商家分页列表")
    public CommonResult<PageResult<AppMerchantRespVO>> getMerchantPage(@Valid AppMerchantPageReqVO pageReqVO) {
        PageResult<MerchantDO> pageResult = merchantService.getMerchantPage(
                BeanUtils.toBean(pageReqVO, cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantPageReqVO.class));
        
        // 转换为 App 端 VO
        List<AppMerchantRespVO> list = pageResult.getList().stream()
                .filter(merchant -> merchant.getBusinessStatus() == 1) // 只返回营业中的商家
                .map(this::buildMerchantRespVO)
                .toList();
        
        return success(new PageResult<>(list, pageResult.getTotal()));
    }

    @GetMapping("/list")
    @Operation(summary = "获得营业中的商家列表")
    public CommonResult<List<AppMerchantRespVO>> getMerchantList(@Valid AppMerchantListReqVO listReqVO) {
        // 创建一个空的查询条件来获取所有商家
        MerchantPageReqVO pageReqVO = new MerchantPageReqVO();
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE); // 不分页，获取所有数据
        List<MerchantDO> merchantList = merchantService.getMerchantPage(pageReqVO).getList();
        
        // 过滤营业中的商家
        List<AppMerchantRespVO> list = merchantList.stream()
                .filter(merchant -> merchant.getBusinessStatus() == 1)
                .map(this::buildMerchantRespVO)
                .toList();
        
        return success(list);
    }

    @GetMapping("/get")
    @Operation(summary = "获得商家详情")
    @Parameter(name = "id", description = "商家编号", required = true, example = "1024")
    public CommonResult<AppMerchantDetailRespVO> getMerchant(@RequestParam("id") Long id) {
        MerchantDO merchant = merchantService.getMerchant(id);
        if (merchant == null || merchant.getBusinessStatus() != 1) {
            return success(null);
        }

        AppMerchantDetailRespVO respVO = BeanUtils.toBean(merchant, AppMerchantDetailRespVO.class);
        
        // 获取商家多媒体内容
        respVO.setMediaList(
                BeanUtils.toBean(merchantMediaService.getMerchantMediaListByMerchantId(id), 
                AppMerchantDetailRespVO.MediaInfo.class));
        
        // 获取推荐菜品（前6个）
        respVO.setRecommendedDishes(
                BeanUtils.toBean(dishService.getRecommendedDishList(id, 6), 
                AppMerchantDetailRespVO.DishInfo.class));
        
        return success(respVO);
    }

    @GetMapping("/nearby")
    @Operation(summary = "获得附近的商家")
    @Parameter(name = "latitude", description = "纬度", required = true, example = "39.908860")
    @Parameter(name = "longitude", description = "经度", required = true, example = "116.397390")
    @Parameter(name = "radius", description = "搜索半径（公里）", example = "5")
    public CommonResult<List<AppMerchantRespVO>> getNearbyMerchants(
            @RequestParam("latitude") Double latitude,
            @RequestParam("longitude") Double longitude,
            @RequestParam(value = "radius", defaultValue = "5") Double radius) {
        
        MerchantPageReqVO pageReqVO = new MerchantPageReqVO();
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<MerchantDO> merchantList = merchantService.getMerchantPage(pageReqVO).getList();
        
        List<AppMerchantRespVO> list = merchantList.stream()
                .filter(merchant -> merchant.getBusinessStatus() != null && merchant.getBusinessStatus() == 1)
                .filter(merchant -> merchant.getLatitude() != null && merchant.getLongitude() != null)
                .map(merchant -> {
                    AppMerchantRespVO vo = buildMerchantRespVO(merchant);
                    double distance = calculateDistance(
                            latitude, longitude,
                            merchant.getLatitude().doubleValue(),
                            merchant.getLongitude().doubleValue());
                    vo.setDistance(distance);
                    return vo;
                })
                .filter(vo -> vo.getDistance() != null && vo.getDistance() <= radius)
                .sorted((a, b) -> Double.compare(a.getDistance(), b.getDistance()))
                .toList();
        
        return success(list);
    }

    /**
     * 构建商家响应 VO
     */
    private AppMerchantRespVO buildMerchantRespVO(MerchantDO merchant) {
        AppMerchantRespVO respVO = BeanUtils.toBean(merchant, AppMerchantRespVO.class);
        
        // 获取商家的封面图片（第一张图片作为封面）
        merchantMediaService.getTopMerchantMediaByMerchantAndType(merchant.getId(), 1, 1)
                .stream()
                .findFirst()
                .ifPresent(media -> respVO.setCoverImage(media.getMediaUrl()));
        
        // 获取推荐菜品数量
        respVO.setRecommendedDishCount(
                dishService.getRecommendedDishList(merchant.getId(), 999).size());
        
        return respVO;
    }

    /** Haversine 距离（公里） */
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

}