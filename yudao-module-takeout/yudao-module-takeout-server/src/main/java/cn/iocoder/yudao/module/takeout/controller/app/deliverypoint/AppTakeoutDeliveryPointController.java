package cn.iocoder.yudao.module.takeout.controller.app.deliverypoint;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.deliverypoint.vo.DeliveryPointPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.deliverypoint.vo.AppDeliveryPointListReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.deliverypoint.vo.AppDeliveryPointRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.deliverypoint.DeliveryPointDO;
import cn.iocoder.yudao.module.takeout.service.deliverypoint.DeliveryPointService;
import cn.iocoder.yudao.module.takeout.framework.order.config.TakeoutOrderProperties;
import cn.iocoder.yudao.module.takeout.util.DeliveryPointOpenHoursUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 App - 外卖取餐点")
@RestController
@RequestMapping("/takeout/delivery-point")
@Validated
@Slf4j
@PermitAll
public class AppTakeoutDeliveryPointController {

    @Resource
    private DeliveryPointService deliveryPointService;

    @Resource
    private TakeoutOrderProperties takeoutOrderProperties;

    @GetMapping("/list")
    @Operation(summary = "获得取餐点列表")
    public CommonResult<List<AppDeliveryPointRespVO>> getDeliveryPointList(@Valid AppDeliveryPointListReqVO listReqVO) {
        // 获取取餐点数据
        List<DeliveryPointDO> list;
        if (listReqVO.getMerchantId() != null) {
            list = deliveryPointService.getDeliveryPointListByMerchantId(listReqVO.getMerchantId());
        } else {
            // 创建一个空的查询条件来获取所有取餐点
            DeliveryPointPageReqVO pageReqVO = new DeliveryPointPageReqVO();
            pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE); // 不分页，获取所有数据
            list = deliveryPointService.getDeliveryPointPage(pageReqVO).getList();
        }
        
        // 过滤启用状态的取餐点
        List<AppDeliveryPointRespVO> result = list.stream()
                .filter(point -> point.getStatus() == 1) // 只返回启用的取餐点
                .map(this::buildDeliveryPointRespVO)
                .collect(Collectors.toList()); // 使用可变集合
        
        // 如果提供了用户位置，计算距离并排序
        if (listReqVO.getLatitude() != null && listReqVO.getLongitude() != null) {
            double radius = listReqVO.getRadius() != null ? listReqVO.getRadius()
                    : takeoutOrderProperties.getDeliveryPointDefaultRadiusKm();
            result.forEach(point -> {
                if (point.getLatitude() != null && point.getLongitude() != null) {
                    double distance = calculateDistance(
                            listReqVO.getLatitude(), listReqVO.getLongitude(),
                            point.getLatitude().doubleValue(), point.getLongitude().doubleValue());
                    point.setDistance(distance);
                }
            });

            result = result.stream()
                    .filter(point -> point.getDistance() == null || point.getDistance() <= radius)
                    .collect(Collectors.toCollection(java.util.ArrayList::new));

            // 按距离排序
            result.sort((p1, p2) -> {
                if (p1.getDistance() == null && p2.getDistance() == null) return 0;
                if (p1.getDistance() == null) return 1;
                if (p2.getDistance() == null) return -1;
                return p1.getDistance().compareTo(p2.getDistance());
            });
        }
        
        return success(result);
    }

    @GetMapping("/list-by-merchant")
    @Operation(summary = "获得指定商家的取餐点列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    public CommonResult<List<AppDeliveryPointRespVO>> getDeliveryPointListByMerchant(@RequestParam("merchantId") Long merchantId) {
        List<DeliveryPointDO> list = deliveryPointService.getDeliveryPointListByMerchantId(merchantId);
        
        List<AppDeliveryPointRespVO> result = list.stream()
                .filter(point -> point.getStatus() == 1)
                .map(this::buildDeliveryPointRespVO)
                .toList();
        
        return success(result);
    }

    @GetMapping("/nearby")
    @Operation(summary = "获得附近的取餐点")
    @Parameters({
            @Parameter(name = "latitude", description = "纬度", required = true, example = "39.908860"),
            @Parameter(name = "longitude", description = "经度", required = true, example = "116.397390"),
            @Parameter(name = "radius", description = "搜索半径（公里）", example = "5"),
            @Parameter(name = "merchantId", description = "商家ID", example = "1024")
    })
    public CommonResult<List<AppDeliveryPointRespVO>> getNearbyDeliveryPoints(
            @RequestParam("latitude") Double latitude,
            @RequestParam("longitude") Double longitude,
            @RequestParam(value = "radius", defaultValue = "5") Double radius,
            @RequestParam(value = "merchantId", required = false) Long merchantId) {
        
        // 获取取餐点数据
        List<DeliveryPointDO> list;
        if (merchantId != null) {
            list = deliveryPointService.getDeliveryPointListByMerchantId(merchantId);
        } else {
            // 创建一个空的查询条件来获取所有取餐点
            DeliveryPointPageReqVO pageReqVO = new DeliveryPointPageReqVO();
            pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE); // 不分页，获取所有数据
            list = deliveryPointService.getDeliveryPointPage(pageReqVO).getList();
        }
        
        List<AppDeliveryPointRespVO> result = list.stream()
                .filter(point -> point.getStatus() == 1)
                .map(this::buildDeliveryPointRespVO)
                .filter(point -> {
                    if (point.getLatitude() == null || point.getLongitude() == null) {
                        return false;
                    }
                    double distance = calculateDistance(
                            latitude, longitude,
                            point.getLatitude().doubleValue(), point.getLongitude().doubleValue());
                    point.setDistance(distance);
                    return distance <= radius;
                })
                .sorted((p1, p2) -> p1.getDistance().compareTo(p2.getDistance()))
                .toList();
        
        return success(result);
    }

    @GetMapping("/get")
    @Operation(summary = "获得取餐点详情")
    @Parameter(name = "id", description = "取餐点编号", required = true, example = "1024")
    public CommonResult<AppDeliveryPointRespVO> getDeliveryPoint(@RequestParam("id") Long id) {
        DeliveryPointDO deliveryPoint = deliveryPointService.getDeliveryPoint(id);
        if (deliveryPoint == null || deliveryPoint.getStatus() != 1) {
            return success(null);
        }

        AppDeliveryPointRespVO respVO = buildDeliveryPointRespVO(deliveryPoint);
        return success(respVO);
    }

    /**
     * 构建取餐点响应 VO
     */
    private AppDeliveryPointRespVO buildDeliveryPointRespVO(DeliveryPointDO deliveryPoint) {
        AppDeliveryPointRespVO respVO = BeanUtils.toBean(deliveryPoint, AppDeliveryPointRespVO.class);
        
        // 解析营业时间
        if (deliveryPoint.getOpenHours() != null) {
            respVO.setOpenHours(deliveryPoint.getOpenHours());
            respVO.setIsOpen(checkIfOpen(deliveryPoint.getOpenHours()));
        }
        
        return respVO;
    }

    /**
     * 检查取餐点是否营业
     */
    private Boolean checkIfOpen(String openHours) {
        return DeliveryPointOpenHoursUtils.isOpenNow(openHours);
    }

    /**
     * 计算两点之间的距离（公里）
     * 使用 Haversine 公式
     */
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // 地球半径（公里）
        
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c;
    }

}