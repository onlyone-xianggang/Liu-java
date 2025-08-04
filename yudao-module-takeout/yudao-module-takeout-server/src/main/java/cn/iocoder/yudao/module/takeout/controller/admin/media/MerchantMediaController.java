package cn.iocoder.yudao.module.takeout.controller.admin.media;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.media.vo.MerchantMediaPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.media.vo.MerchantMediaRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.media.vo.MerchantMediaSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.media.MerchantMediaDO;
import cn.iocoder.yudao.module.takeout.service.media.MerchantMediaService;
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

@Tag(name = "管理后台 - 商家厨房多媒体")
@RestController
@RequestMapping("/takeout/merchant-media")
@Validated
@Slf4j
public class MerchantMediaController {

    @Resource
    private MerchantMediaService merchantMediaService;

    @PostMapping("/create")
    @Operation(summary = "创建商家厨房多媒体")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-media:create')")
    public CommonResult<Long> createMerchantMedia(@Valid @RequestBody MerchantMediaSaveReqVO createReqVO) {
        return success(merchantMediaService.createMerchantMedia(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新商家厨房多媒体")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-media:update')")
    public CommonResult<Boolean> updateMerchantMedia(@Valid @RequestBody MerchantMediaSaveReqVO updateReqVO) {
        merchantMediaService.updateMerchantMedia(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除商家厨房多媒体")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('takeout:merchant-media:delete')")
    public CommonResult<Boolean> deleteMerchantMedia(@RequestParam("id") Long id) {
        merchantMediaService.deleteMerchantMedia(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得商家厨房多媒体")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-media:query')")
    public CommonResult<MerchantMediaRespVO> getMerchantMedia(@RequestParam("id") Long id) {
        MerchantMediaDO media = merchantMediaService.getMerchantMedia(id);
        return success(BeanUtils.toBean(media, MerchantMediaRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得商家厨房多媒体分页")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-media:query')")
    public CommonResult<PageResult<MerchantMediaRespVO>> getMerchantMediaPage(@Valid MerchantMediaPageReqVO pageReqVO) {
        PageResult<MerchantMediaDO> pageResult = merchantMediaService.getMerchantMediaPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, MerchantMediaRespVO.class));
    }

    @GetMapping("/list-by-merchant")
    @Operation(summary = "获得商家的多媒体列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-media:query')")
    public CommonResult<List<MerchantMediaRespVO>> getMerchantMediaListByMerchant(@RequestParam("merchantId") Long merchantId) {
        List<MerchantMediaDO> list = merchantMediaService.getMerchantMediaListByMerchantId(merchantId);
        return success(BeanUtils.toBean(list, MerchantMediaRespVO.class));
    }

    @GetMapping("/list-by-merchant-type")
    @Operation(summary = "获得商家指定类型的多媒体列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @Parameter(name = "mediaType", description = "媒体类型", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-media:query')")
    public CommonResult<List<MerchantMediaRespVO>> getMerchantMediaListByMerchantAndType(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam("mediaType") Integer mediaType) {
        List<MerchantMediaDO> list = merchantMediaService.getMerchantMediaListByMerchantAndType(merchantId, mediaType);
        return success(BeanUtils.toBean(list, MerchantMediaRespVO.class));
    }

    @GetMapping("/top-by-merchant-type")
    @Operation(summary = "获得商家指定类型的前N个多媒体")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @Parameter(name = "mediaType", description = "媒体类型", required = true, example = "1")
    @Parameter(name = "limit", description = "数量限制", example = "5")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-media:query')")
    public CommonResult<List<MerchantMediaRespVO>> getTopMerchantMediaByMerchantAndType(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam("mediaType") Integer mediaType,
            @RequestParam(value = "limit", defaultValue = "5") Integer limit) {
        List<MerchantMediaDO> list = merchantMediaService.getTopMerchantMediaByMerchantAndType(merchantId, mediaType, limit);
        return success(BeanUtils.toBean(list, MerchantMediaRespVO.class));
    }

    @GetMapping("/live-list")
    @Operation(summary = "获得直播列表")
    @Parameter(name = "liveStatus", description = "直播状态", example = "1")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-media:query')")
    public CommonResult<List<MerchantMediaRespVO>> getLiveList(
            @RequestParam(value = "liveStatus", required = false) Integer liveStatus) {
        List<MerchantMediaDO> list = merchantMediaService.getLiveList(liveStatus);
        return success(BeanUtils.toBean(list, MerchantMediaRespVO.class));
    }

    @GetMapping("/pending-audit-list")
    @Operation(summary = "获得待审核列表")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-media:audit')")
    public CommonResult<List<MerchantMediaRespVO>> getPendingAuditList() {
        List<MerchantMediaDO> list = merchantMediaService.getPendingAuditList();
        return success(BeanUtils.toBean(list, MerchantMediaRespVO.class));
    }

    @PutMapping("/approve")
    @Operation(summary = "审核通过")
    @Parameter(name = "id", description = "多媒体ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-media:audit')")
    public CommonResult<Boolean> approveMedia(@RequestParam("id") Long id) {
        merchantMediaService.approveMedia(id);
        return success(true);
    }

    @PutMapping("/reject")
    @Operation(summary = "审核拒绝")
    @Parameter(name = "id", description = "多媒体ID", required = true, example = "1024")
    @Parameter(name = "reason", description = "拒绝原因", example = "内容不符合规范")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-media:audit')")
    public CommonResult<Boolean> rejectMedia(@RequestParam("id") Long id,
                                           @RequestParam(value = "reason", defaultValue = "内容不符合规范") String reason) {
        merchantMediaService.rejectMedia(id, reason);
        return success(true);
    }

    @PutMapping("/start-live")
    @Operation(summary = "开始直播")
    @Parameter(name = "id", description = "多媒体ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-media:live')")
    public CommonResult<Boolean> startLive(@RequestParam("id") Long id) {
        merchantMediaService.startLive(id);
        return success(true);
    }

    @PutMapping("/end-live")
    @Operation(summary = "结束直播")
    @Parameter(name = "id", description = "多媒体ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-media:live')")
    public CommonResult<Boolean> endLive(@RequestParam("id") Long id) {
        merchantMediaService.endLive(id);
        return success(true);
    }

    @PostMapping("/auto-start-scheduled-live")
    @Operation(summary = "自动开始计划的直播")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-media:live')")
    public CommonResult<Integer> autoStartScheduledLive() {
        int startedCount = merchantMediaService.autoStartScheduledLive();
        return success(startedCount);
    }

    @PostMapping("/auto-end-expired-live")
    @Operation(summary = "自动结束过期的直播")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-media:live')")
    public CommonResult<Integer> autoEndExpiredLive() {
        int endedCount = merchantMediaService.autoEndExpiredLive();
        return success(endedCount);
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取统计信息")
    @Parameter(name = "merchantId", description = "商家ID", example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-media:query')")
    public CommonResult<MerchantMediaService.MediaStatistics> getStatistics(
            @RequestParam(value = "merchantId", required = false) Long merchantId) {
        MerchantMediaService.MediaStatistics statistics = merchantMediaService.getStatistics(merchantId);
        return success(statistics);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出商家厨房多媒体 Excel")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-media:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportMerchantMediaExcel(@Valid MerchantMediaPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<MerchantMediaDO> list = merchantMediaService.getMerchantMediaList(pageReqVO);
        // 导出 Excel
        ExcelUtils.write(response, "商家厨房多媒体.xls", "数据", MerchantMediaRespVO.class,
                        BeanUtils.toBean(list, MerchantMediaRespVO.class));
    }

}