package cn.iocoder.yudao.module.takeout.service.media;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.media.vo.MerchantMediaPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.media.vo.MerchantMediaSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.media.MerchantMediaDO;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商家厨房多媒体 Service 接口
 *
 * @author 芋道源码
 */
public interface MerchantMediaService {

    /**
     * 创建商家厨房多媒体
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createMerchantMedia(@Valid MerchantMediaSaveReqVO createReqVO);

    /**
     * 更新商家厨房多媒体
     *
     * @param updateReqVO 更新信息
     */
    void updateMerchantMedia(@Valid MerchantMediaSaveReqVO updateReqVO);

    /**
     * 删除商家厨房多媒体
     *
     * @param id 编号
     */
    void deleteMerchantMedia(Long id);

    /**
     * 获得商家厨房多媒体
     *
     * @param id 编号
     * @return 商家厨房多媒体
     */
    MerchantMediaDO getMerchantMedia(Long id);

    /**
     * 获得商家厨房多媒体分页
     *
     * @param pageReqVO 分页查询
     * @return 商家厨房多媒体分页
     */
    PageResult<MerchantMediaDO> getMerchantMediaPage(MerchantMediaPageReqVO pageReqVO);

    /**
     * 获得商家厨房多媒体列表，用于导出
     *
     * @param exportReqVO 查询条件
     * @return 商家厨房多媒体列表
     */
    List<MerchantMediaDO> getMerchantMediaList(MerchantMediaPageReqVO exportReqVO);

    /**
     * 获得商家的多媒体列表
     *
     * @param merchantId 商家ID
     * @return 多媒体列表
     */
    List<MerchantMediaDO> getMerchantMediaListByMerchantId(Long merchantId);

    /**
     * 获得商家指定类型的多媒体列表
     *
     * @param merchantId 商家ID
     * @param mediaType  媒体类型
     * @return 多媒体列表
     */
    List<MerchantMediaDO> getMerchantMediaListByMerchantAndType(Long merchantId, Integer mediaType);

    /**
     * 获得商家指定类型的前N个多媒体
     *
     * @param merchantId 商家ID
     * @param mediaType  媒体类型
     * @param limit      数量限制
     * @return 多媒体列表
     */
    List<MerchantMediaDO> getTopMerchantMediaByMerchantAndType(Long merchantId, Integer mediaType, Integer limit);

    /**
     * 获得直播列表
     *
     * @param liveStatus 直播状态
     * @return 直播列表
     */
    List<MerchantMediaDO> getLiveList(Integer liveStatus);

    /**
     * 获得待审核列表
     *
     * @return 待审核列表
     */
    List<MerchantMediaDO> getPendingAuditList();

    /**
     * 审核通过
     *
     * @param id 多媒体ID
     */
    void approveMedia(Long id);

    /**
     * 审核拒绝
     *
     * @param id     多媒体ID
     * @param reason 拒绝原因
     */
    void rejectMedia(Long id, String reason);

    /**
     * 开始直播
     *
     * @param id 多媒体ID
     */
    void startLive(Long id);

    /**
     * 结束直播
     *
     * @param id 多媒体ID
     */
    void endLive(Long id);

    /**
     * 自动开始计划的直播
     *
     * @return 开始的直播数量
     */
    int autoStartScheduledLive();

    /**
     * 自动结束过期的直播
     *
     * @return 结束的直播数量
     */
    int autoEndExpiredLive();

    /**
     * 获取统计信息
     *
     * @param merchantId 商家ID
     * @return 统计信息
     */
    MediaStatistics getStatistics(Long merchantId);

    /**
     * 校验商家厨房多媒体是否存在
     *
     * @param id 商家厨房多媒体编号
     */
    void validateMerchantMediaExists(Long id);

    /**
     * 多媒体统计信息
     */
    class MediaStatistics {
        private Long totalCount;        // 总数量
        private Long imageCount;        // 图片数量
        private Long videoCount;        // 视频数量
        private Long liveCount;         // 直播数量
        private Long pendingCount;      // 待审核数量
        private Long approvedCount;     // 已通过数量
        private Long rejectedCount;     // 已拒绝数量

        // Getters and Setters
        public Long getTotalCount() { return totalCount; }
        public void setTotalCount(Long totalCount) { this.totalCount = totalCount; }
        public Long getImageCount() { return imageCount; }
        public void setImageCount(Long imageCount) { this.imageCount = imageCount; }
        public Long getVideoCount() { return videoCount; }
        public void setVideoCount(Long videoCount) { this.videoCount = videoCount; }
        public Long getLiveCount() { return liveCount; }
        public void setLiveCount(Long liveCount) { this.liveCount = liveCount; }
        public Long getPendingCount() { return pendingCount; }
        public void setPendingCount(Long pendingCount) { this.pendingCount = pendingCount; }
        public Long getApprovedCount() { return approvedCount; }
        public void setApprovedCount(Long approvedCount) { this.approvedCount = approvedCount; }
        public Long getRejectedCount() { return rejectedCount; }
        public void setRejectedCount(Long rejectedCount) { this.rejectedCount = rejectedCount; }
    }

}