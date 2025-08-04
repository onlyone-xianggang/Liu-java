package cn.iocoder.yudao.module.takeout.controller.admin.announcement;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.announcement.vo.MerchantAnnouncementPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.announcement.vo.MerchantAnnouncementRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.announcement.vo.MerchantAnnouncementSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.announcement.MerchantAnnouncementDO;
import cn.iocoder.yudao.module.takeout.service.announcement.MerchantAnnouncementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;

@Tag(name = "管理后台 - 商家公告")
@RestController
@RequestMapping("/takeout/merchant-announcement")
@Validated
public class MerchantAnnouncementController {

    @Resource
    private MerchantAnnouncementService merchantAnnouncementService;

    @PostMapping("/create")
    @Operation(summary = "创建商家公告")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-announcement:create')")
    public CommonResult<Long> createMerchantAnnouncement(@Valid @RequestBody MerchantAnnouncementSaveReqVO createReqVO) {
        return success(merchantAnnouncementService.createMerchantAnnouncement(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新商家公告")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-announcement:update')")
    public CommonResult<Boolean> updateMerchantAnnouncement(@Valid @RequestBody MerchantAnnouncementSaveReqVO updateReqVO) {
        merchantAnnouncementService.updateMerchantAnnouncement(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除商家公告")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('takeout:merchant-announcement:delete')")
    public CommonResult<Boolean> deleteMerchantAnnouncement(@RequestParam("id") Long id) {
        merchantAnnouncementService.deleteMerchantAnnouncement(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得商家公告")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-announcement:query')")
    public CommonResult<MerchantAnnouncementRespVO> getMerchantAnnouncement(@RequestParam("id") Long id) {
        MerchantAnnouncementDO merchantAnnouncement = merchantAnnouncementService.getMerchantAnnouncement(id);
        return success(BeanUtils.toBean(merchantAnnouncement, MerchantAnnouncementRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得商家公告分页")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-announcement:query')")
    public CommonResult<PageResult<MerchantAnnouncementRespVO>> getMerchantAnnouncementPage(@Valid MerchantAnnouncementPageReqVO pageReqVO) {
        PageResult<MerchantAnnouncementDO> pageResult = merchantAnnouncementService.getMerchantAnnouncementPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, MerchantAnnouncementRespVO.class));
    }

    @GetMapping("/list-by-merchant")
    @Operation(summary = "获得商家的公告列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-announcement:query')")
    public CommonResult<List<MerchantAnnouncementRespVO>> getMerchantAnnouncementListByMerchantId(@RequestParam("merchantId") Long merchantId) {
        List<MerchantAnnouncementDO> list = merchantAnnouncementService.getMerchantAnnouncementListByMerchantId(merchantId);
        return success(BeanUtils.toBean(list, MerchantAnnouncementRespVO.class));
    }

    @GetMapping("/active-list")
    @Operation(summary = "获得所有启用的公告列表")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-announcement:query')")
    public CommonResult<List<MerchantAnnouncementRespVO>> getActiveAnnouncementList() {
        List<MerchantAnnouncementDO> list = merchantAnnouncementService.getActiveAnnouncementList();
        return success(BeanUtils.toBean(list, MerchantAnnouncementRespVO.class));
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新公告状态")
    @Parameter(name = "id", description = "公告ID", required = true, example = "1024")
    @Parameter(name = "status", description = "状态（0禁用/1启用）", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-announcement:update')")
    public CommonResult<Boolean> updateAnnouncementStatus(@RequestParam("id") Long id,
                                                           @RequestParam("status") Integer status) {
        merchantAnnouncementService.updateAnnouncementStatus(id, status);
        return success(true);
    }

    @PutMapping("/update-sort")
    @Operation(summary = "批量更新排序")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-announcement:update')")
    public CommonResult<Boolean> updateAnnouncementSort(@RequestParam("ids") List<Long> ids,
                                                         @RequestParam("sortOrders") List<Integer> sortOrders) {
        merchantAnnouncementService.updateAnnouncementSort(ids, sortOrders);
        return success(true);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出商家公告 Excel")
    @PreAuthorize("@ss.hasPermission('takeout:merchant-announcement:export')")
    public void exportMerchantAnnouncementExcel(@Valid MerchantAnnouncementPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<MerchantAnnouncementDO> list = merchantAnnouncementService.getMerchantAnnouncementPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "商家公告.xls", "数据", MerchantAnnouncementRespVO.class,
                        BeanUtils.toBean(list, MerchantAnnouncementRespVO.class));
    }

}