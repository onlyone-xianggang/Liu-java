package cn.iocoder.yudao.module.takeout.service.media;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.media.vo.MerchantMediaPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.media.vo.MerchantMediaSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.media.MerchantMediaDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.media.MerchantMediaMapper;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.*;

/**
 * 商家厨房多媒体 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class MerchantMediaServiceImpl implements MerchantMediaService {

    @Resource
    private MerchantMediaMapper merchantMediaMapper;

    @Resource
    private MerchantService merchantService;

    @Override
    public Long createMerchantMedia(@Valid MerchantMediaSaveReqVO createReqVO) {
        // 校验商家存在
        merchantService.validateMerchantExists(createReqVO.getMerchantId());
        
        // 插入
        MerchantMediaDO media = BeanUtils.toBean(createReqVO, MerchantMediaDO.class);
        
        // 设置默认值
        if (media.getStatus() == null) {
            media.setStatus(MerchantMediaDO.Status.PENDING); // 默认待审核
        }
        if (media.getSortOrder() == null) {
            media.setSortOrder(0);
        }
        // 如果是直播且没有设置状态，默认为待开始
        if (MerchantMediaDO.MediaType.LIVE.equals(media.getMediaType()) && media.getLiveStatus() == null) {
            media.setLiveStatus(MerchantMediaDO.LiveStatus.WAITING);
        }
        
        merchantMediaMapper.insert(media);
        
        log.info("创建商家多媒体：商家ID={}, 媒体类型={}, 标题={}", 
                createReqVO.getMerchantId(), createReqVO.getMediaType(), createReqVO.getTitle());
        
        return media.getId();
    }

    @Override
    public void updateMerchantMedia(@Valid MerchantMediaSaveReqVO updateReqVO) {
        // 校验存在
        validateMerchantMediaExists(updateReqVO.getId());
        // 校验商家存在
        merchantService.validateMerchantExists(updateReqVO.getMerchantId());
        
        // 更新
        MerchantMediaDO updateObj = BeanUtils.toBean(updateReqVO, MerchantMediaDO.class);
        merchantMediaMapper.updateById(updateObj);
    }

    @Override
    public void deleteMerchantMedia(Long id) {
        // 校验存在
        validateMerchantMediaExists(id);
        // 删除
        merchantMediaMapper.deleteById(id);
    }

    @Override
    public void validateMerchantMediaExists(Long id) {
        if (merchantMediaMapper.selectById(id) == null) {
            throw exception(MERCHANT_NOT_EXISTS); // 可以增加专门的错误码
        }
    }

    @Override
    public MerchantMediaDO getMerchantMedia(Long id) {
        return merchantMediaMapper.selectById(id);
    }

    @Override
    public PageResult<MerchantMediaDO> getMerchantMediaPage(MerchantMediaPageReqVO pageReqVO) {
        return merchantMediaMapper.selectPage(pageReqVO);
    }

    @Override
    public List<MerchantMediaDO> getMerchantMediaList(MerchantMediaPageReqVO exportReqVO) {
        return merchantMediaMapper.selectPage(exportReqVO).getList();
    }

    @Override
    public List<MerchantMediaDO> getMerchantMediaListByMerchantId(Long merchantId) {
        return merchantMediaMapper.selectListByMerchantId(merchantId);
    }

    @Override
    public List<MerchantMediaDO> getMerchantMediaListByMerchantAndType(Long merchantId, Integer mediaType) {
        return merchantMediaMapper.selectListByMerchantAndType(merchantId, mediaType);
    }

    @Override
    public List<MerchantMediaDO> getTopMerchantMediaByMerchantAndType(Long merchantId, Integer mediaType, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10; // 默认10个
        }
        return merchantMediaMapper.selectTopByMerchantAndType(merchantId, mediaType, limit);
    }

    @Override
    public List<MerchantMediaDO> getLiveList(Integer liveStatus) {
        return merchantMediaMapper.selectLiveList(liveStatus);
    }

    @Override
    public List<MerchantMediaDO> getPendingAuditList() {
        return merchantMediaMapper.selectPendingAuditList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveMedia(Long id) {
        MerchantMediaDO media = getMerchantMedia(id);
        if (media == null) {
            throw exception(MERCHANT_NOT_EXISTS); // 可以增加专门的错误码
        }

        // 更新审核状态
        MerchantMediaDO updateObj = new MerchantMediaDO();
        updateObj.setId(id);
        updateObj.setStatus(MerchantMediaDO.Status.APPROVED);
        merchantMediaMapper.updateById(updateObj);

        log.info("审核通过多媒体：媒体ID={}, 标题={}", id, media.getTitle());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectMedia(Long id, String reason) {
        MerchantMediaDO media = getMerchantMedia(id);
        if (media == null) {
            throw exception(MERCHANT_NOT_EXISTS); // 可以增加专门的错误码
        }

        // 更新审核状态
        MerchantMediaDO updateObj = new MerchantMediaDO();
        updateObj.setId(id);
        updateObj.setStatus(MerchantMediaDO.Status.REJECTED);
        // 可以考虑增加拒绝原因字段
        merchantMediaMapper.updateById(updateObj);

        log.info("审核拒绝多媒体：媒体ID={}, 标题={}, 拒绝原因={}", id, media.getTitle(), reason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startLive(Long id) {
        MerchantMediaDO media = getMerchantMedia(id);
        if (media == null) {
            throw exception(MERCHANT_NOT_EXISTS); // 可以增加专门的错误码
        }

        if (!MerchantMediaDO.MediaType.LIVE.equals(media.getMediaType())) {
            throw exception(MERCHANT_NOT_EXISTS); // 可以增加专门的错误码: 不是直播类型
        }

        // 更新直播状态
        MerchantMediaDO updateObj = new MerchantMediaDO();
        updateObj.setId(id);
        updateObj.setLiveStatus(MerchantMediaDO.LiveStatus.LIVE);
        // 如果没有设置开始时间，设置为当前时间
        if (media.getScheduledStart() == null) {
            updateObj.setScheduledStart(LocalDateTime.now());
        }
        merchantMediaMapper.updateById(updateObj);

        log.info("开始直播：媒体ID={}, 标题={}", id, media.getTitle());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void endLive(Long id) {
        MerchantMediaDO media = getMerchantMedia(id);
        if (media == null) {
            throw exception(MERCHANT_NOT_EXISTS); // 可以增加专门的错误码
        }

        if (!MerchantMediaDO.MediaType.LIVE.equals(media.getMediaType())) {
            throw exception(MERCHANT_NOT_EXISTS); // 可以增加专门的错误码: 不是直播类型
        }

        // 更新直播状态
        MerchantMediaDO updateObj = new MerchantMediaDO();
        updateObj.setId(id);
        updateObj.setLiveStatus(MerchantMediaDO.LiveStatus.ENDED);
        // 如果没有设置结束时间，设置为当前时间
        if (media.getScheduledEnd() == null) {
            updateObj.setScheduledEnd(LocalDateTime.now());
        }
        merchantMediaMapper.updateById(updateObj);

        log.info("结束直播：媒体ID={}, 标题={}", id, media.getTitle());
    }

    @Override
    @Async
    @Transactional(rollbackFor = Exception.class)
    public int autoStartScheduledLive() {
        LocalDateTime now = LocalDateTime.now();
        List<MerchantMediaDO> scheduledLiveList = merchantMediaMapper.selectScheduledLiveList(now);

        int startedCount = 0;
        for (MerchantMediaDO media : scheduledLiveList) {
            try {
                startLive(media.getId());
                startedCount++;
            } catch (Exception e) {
                log.error("自动开始直播失败：媒体ID={}, 错误信息={}", media.getId(), e.getMessage());
            }
        }

        if (startedCount > 0) {
            log.info("自动开始计划直播：开始数量={}", startedCount);
        }

        return startedCount;
    }

    @Override
    @Async
    @Transactional(rollbackFor = Exception.class)
    public int autoEndExpiredLive() {
        LocalDateTime now = LocalDateTime.now();
        List<MerchantMediaDO> expiredLiveList = merchantMediaMapper.selectExpiredLiveList(now);

        int endedCount = 0;
        for (MerchantMediaDO media : expiredLiveList) {
            try {
                endLive(media.getId());
                endedCount++;
            } catch (Exception e) {
                log.error("自动结束直播失败：媒体ID={}, 错误信息={}", media.getId(), e.getMessage());
            }
        }

        if (endedCount > 0) {
            log.info("自动结束过期直播：结束数量={}", endedCount);
        }

        return endedCount;
    }

    @Override
    public MediaStatistics getStatistics(Long merchantId) {
        MediaStatistics statistics = new MediaStatistics();
        
        if (merchantId != null) {
            // 商家维度统计
            statistics.setTotalCount(merchantMediaMapper.selectCountByMerchantId(merchantId));
            statistics.setImageCount(merchantMediaMapper.selectCountByMerchantAndType(merchantId, MerchantMediaDO.MediaType.IMAGE));
            statistics.setVideoCount(merchantMediaMapper.selectCountByMerchantAndType(merchantId, MerchantMediaDO.MediaType.VIDEO));
            statistics.setLiveCount(merchantMediaMapper.selectCountByMerchantAndType(merchantId, MerchantMediaDO.MediaType.LIVE));
        } else {
            // 全局统计
            statistics.setPendingCount(merchantMediaMapper.selectCountByStatus(MerchantMediaDO.Status.PENDING));
            statistics.setApprovedCount(merchantMediaMapper.selectCountByStatus(MerchantMediaDO.Status.APPROVED));
            statistics.setRejectedCount(merchantMediaMapper.selectCountByStatus(MerchantMediaDO.Status.REJECTED));
            statistics.setTotalCount(statistics.getPendingCount() + statistics.getApprovedCount() + statistics.getRejectedCount());
        }
        
        return statistics;
    }

}