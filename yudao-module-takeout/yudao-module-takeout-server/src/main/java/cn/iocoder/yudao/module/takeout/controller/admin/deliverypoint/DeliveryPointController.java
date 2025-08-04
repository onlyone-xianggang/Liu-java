package cn.iocoder.yudao.module.takeout.controller.admin.deliverypoint;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.deliverypoint.vo.DeliveryPointPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.deliverypoint.vo.DeliveryPointRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.deliverypoint.vo.DeliveryPointSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.deliverypoint.DeliveryPointDO;
import cn.iocoder.yudao.module.takeout.service.deliverypoint.DeliveryPointService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 外卖取餐点")
@RestController
@RequestMapping("/takeout/delivery-point")
@Validated
@Slf4j
public class DeliveryPointController {

    @Resource
    private DeliveryPointService deliveryPointService;

    @PostMapping("/create")
    @Operation(summary = "创建取餐点")
    @PreAuthorize("@ss.hasPermission('takeout:delivery-point:create')")
    public CommonResult<Long> createDeliveryPoint(@Valid @RequestBody DeliveryPointSaveReqVO createReqVO) {
        return success(deliveryPointService.createDeliveryPoint(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新取餐点")
    @PreAuthorize("@ss.hasPermission('takeout:delivery-point:update')")
    public CommonResult<Boolean> updateDeliveryPoint(@Valid @RequestBody DeliveryPointSaveReqVO updateReqVO) {
        deliveryPointService.updateDeliveryPoint(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除取餐点")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('takeout:delivery-point:delete')")
    public CommonResult<Boolean> deleteDeliveryPoint(@RequestParam("id") Long id) {
        deliveryPointService.deleteDeliveryPoint(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得取餐点")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:delivery-point:query')")
    public CommonResult<DeliveryPointRespVO> getDeliveryPoint(@RequestParam("id") Long id) {
        DeliveryPointDO deliveryPoint = deliveryPointService.getDeliveryPoint(id);
        return success(BeanUtils.toBean(deliveryPoint, DeliveryPointRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得取餐点分页")
    @PreAuthorize("@ss.hasPermission('takeout:delivery-point:query')")
    public CommonResult<PageResult<DeliveryPointRespVO>> getDeliveryPointPage(@Valid DeliveryPointPageReqVO pageReqVO) {
        PageResult<DeliveryPointDO> pageResult = deliveryPointService.getDeliveryPointPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, DeliveryPointRespVO.class));
    }

    @GetMapping("/list-by-merchant")
    @Operation(summary = "获得商家的取餐点列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:delivery-point:query')")
    public CommonResult<List<DeliveryPointRespVO>> getDeliveryPointListByMerchant(@RequestParam("merchantId") Long merchantId) {
        List<DeliveryPointDO> list = deliveryPointService.getDeliveryPointListByMerchantId(merchantId);
        return success(BeanUtils.toBean(list, DeliveryPointRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出取餐点 Excel")
    @PreAuthorize("@ss.hasPermission('takeout:delivery-point:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportDeliveryPointExcel(@Valid DeliveryPointPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DeliveryPointDO> list = deliveryPointService.getDeliveryPointList(pageReqVO);
        // 导出 Excel
        ExcelUtils.write(response, "取餐点.xls", "数据", DeliveryPointRespVO.class,
                        BeanUtils.toBean(list, DeliveryPointRespVO.class));
    }

}