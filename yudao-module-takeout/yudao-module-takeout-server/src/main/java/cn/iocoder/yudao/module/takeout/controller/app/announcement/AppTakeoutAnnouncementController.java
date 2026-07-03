package cn.iocoder.yudao.module.takeout.controller.app.announcement;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.app.announcement.vo.AppAnnouncementRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.announcement.MerchantAnnouncementDO;
import cn.iocoder.yudao.module.takeout.service.announcement.MerchantAnnouncementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 App - 外卖公告")
@RestController
@RequestMapping("/takeout/announcement")
@Validated
@Slf4j
@PermitAll
public class AppTakeoutAnnouncementController {

    @Resource
    private MerchantAnnouncementService merchantAnnouncementService;

    @GetMapping("/latest")
    @Operation(summary = "获得最新公告列表")
    @Parameter(name = "limit", description = "数量限制", example = "5")
    public CommonResult<List<AppAnnouncementRespVO>> getLatestAnnouncements(
            @RequestParam(value = "limit", defaultValue = "5") Integer limit) {
        
        // 获取所有启用的公告
        List<MerchantAnnouncementDO> announcements = merchantAnnouncementService.getActiveAnnouncementList();
        
        // 过滤有效期内的公告，按创建时间降序排序，取前limit个
        List<AppAnnouncementRespVO> result = announcements.stream()
                .filter(this::isAnnouncementValid)
                .sorted((a1, a2) -> a2.getCreateTime().compareTo(a1.getCreateTime()))
                .limit(limit)
                .map(this::buildAnnouncementRespVO)
                .toList();
        
        return success(result);
    }

    @GetMapping("/list-by-merchant")
    @Operation(summary = "获得指定商家的公告列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @Parameter(name = "limit", description = "数量限制", example = "10")
    public CommonResult<List<AppAnnouncementRespVO>> getAnnouncementsByMerchant(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam(value = "limit", defaultValue = "10") Integer limit) {
        
        List<MerchantAnnouncementDO> announcements = merchantAnnouncementService
                .getMerchantAnnouncementListByMerchantId(merchantId);
        
        // 过滤启用且有效期内的公告
        List<AppAnnouncementRespVO> result = announcements.stream()
                .filter(announcement -> announcement.getStatus() == 1) // 启用状态
                .filter(this::isAnnouncementValid)
                .sorted((a1, a2) -> a2.getCreateTime().compareTo(a1.getCreateTime()))
                .limit(limit)
                .map(this::buildAnnouncementRespVO)
                .toList();
        
        return success(result);
    }

    @GetMapping("/get")
    @Operation(summary = "获得公告详情")
    @Parameter(name = "id", description = "公告ID", required = true, example = "1024")
    public CommonResult<AppAnnouncementRespVO> getAnnouncement(@RequestParam("id") Long id) {
        MerchantAnnouncementDO announcement = merchantAnnouncementService.getMerchantAnnouncement(id);
        
        if (announcement == null || announcement.getStatus() != 1 || !isAnnouncementValid(announcement)) {
            return success(null);
        }
        
        return success(buildAnnouncementRespVO(announcement));
    }

    /**
     * 构建公告响应VO
     */
    private AppAnnouncementRespVO buildAnnouncementRespVO(MerchantAnnouncementDO announcement) {
        AppAnnouncementRespVO respVO = BeanUtils.toBean(announcement, AppAnnouncementRespVO.class);
        
        // 设置公告类型名称（暂时设置为店铺公告）
        respVO.setAnnouncementTypeName("店铺公告");
        
        // 计算是否为新公告（3天内创建的）
        LocalDateTime threeDaysAgo = LocalDateTime.now().minusDays(3);
        respVO.setIsNew(announcement.getCreateTime().isAfter(threeDaysAgo));
        
        return respVO;
    }

    /**
     * 检查公告是否在有效期内
     */
    private boolean isAnnouncementValid(MerchantAnnouncementDO announcement) {
        // 目前公告表没有有效期字段，只检查状态
        return announcement.getStatus() == 1;
    }

    /**
     * 获取公告类型名称（暂时固定为店铺公告）
     */
    private String getAnnouncementTypeName() {
        return "店铺公告";
    }
}
