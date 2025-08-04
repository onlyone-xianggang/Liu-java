package cn.iocoder.yudao.module.takeout.dal.mysql.media;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.admin.media.vo.MerchantMediaPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.media.MerchantMediaDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 商家厨房多媒体 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface MerchantMediaMapper extends BaseMapperX<MerchantMediaDO> {

    default PageResult<MerchantMediaDO> selectPage(MerchantMediaPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MerchantMediaDO>()
                .eqIfPresent(MerchantMediaDO::getMerchantId, reqVO.getMerchantId())
                .eqIfPresent(MerchantMediaDO::getMediaType, reqVO.getMediaType())
                .eqIfPresent(MerchantMediaDO::getLiveStatus, reqVO.getLiveStatus())
                .eqIfPresent(MerchantMediaDO::getStatus, reqVO.getStatus())
                .likeIfPresent(MerchantMediaDO::getTitle, reqVO.getTitle())
                .betweenIfPresent(MerchantMediaDO::getCreateTime, reqVO.getCreateTime())
                .orderByAsc(MerchantMediaDO::getSortOrder)
                .orderByDesc(MerchantMediaDO::getId));
    }

    default List<MerchantMediaDO> selectListByMerchantId(Long merchantId) {
        return selectList(new LambdaQueryWrapperX<MerchantMediaDO>()
                .eq(MerchantMediaDO::getMerchantId, merchantId)
                .eq(MerchantMediaDO::getStatus, MerchantMediaDO.Status.APPROVED) // 只查询已通过审核的
                .orderByAsc(MerchantMediaDO::getSortOrder)
                .orderByDesc(MerchantMediaDO::getId));
    }

    default List<MerchantMediaDO> selectListByMerchantAndType(Long merchantId, Integer mediaType) {
        return selectList(new LambdaQueryWrapperX<MerchantMediaDO>()
                .eq(MerchantMediaDO::getMerchantId, merchantId)
                .eq(MerchantMediaDO::getMediaType, mediaType)
                .eq(MerchantMediaDO::getStatus, MerchantMediaDO.Status.APPROVED)
                .orderByAsc(MerchantMediaDO::getSortOrder)
                .orderByDesc(MerchantMediaDO::getId));
    }

    default List<MerchantMediaDO> selectLiveList(Integer liveStatus) {
        return selectList(new LambdaQueryWrapperX<MerchantMediaDO>()
                .eq(MerchantMediaDO::getMediaType, MerchantMediaDO.MediaType.LIVE)
                .eqIfPresent(MerchantMediaDO::getLiveStatus, liveStatus)
                .eq(MerchantMediaDO::getStatus, MerchantMediaDO.Status.APPROVED)
                .orderByAsc(MerchantMediaDO::getScheduledStart));
    }

    default List<MerchantMediaDO> selectPendingAuditList() {
        return selectList(new LambdaQueryWrapperX<MerchantMediaDO>()
                .eq(MerchantMediaDO::getStatus, MerchantMediaDO.Status.PENDING)
                .orderByAsc(MerchantMediaDO::getCreateTime));
    }

    default List<MerchantMediaDO> selectScheduledLiveList(LocalDateTime now) {
        return selectList(new LambdaQueryWrapperX<MerchantMediaDO>()
                .eq(MerchantMediaDO::getMediaType, MerchantMediaDO.MediaType.LIVE)
                .eq(MerchantMediaDO::getLiveStatus, MerchantMediaDO.LiveStatus.WAITING)
                .le(MerchantMediaDO::getScheduledStart, now)
                .eq(MerchantMediaDO::getStatus, MerchantMediaDO.Status.APPROVED)
                .orderByAsc(MerchantMediaDO::getScheduledStart));
    }

    default List<MerchantMediaDO> selectExpiredLiveList(LocalDateTime now) {
        return selectList(new LambdaQueryWrapperX<MerchantMediaDO>()
                .eq(MerchantMediaDO::getMediaType, MerchantMediaDO.MediaType.LIVE)
                .eq(MerchantMediaDO::getLiveStatus, MerchantMediaDO.LiveStatus.LIVE)
                .le(MerchantMediaDO::getScheduledEnd, now)
                .orderByAsc(MerchantMediaDO::getScheduledEnd));
    }

    default Long selectCountByMerchantId(Long merchantId) {
        return selectCount(MerchantMediaDO::getMerchantId, merchantId);
    }

    default Long selectCountByMerchantAndType(Long merchantId, Integer mediaType) {
        return selectCount(new LambdaQueryWrapperX<MerchantMediaDO>()
                .eq(MerchantMediaDO::getMerchantId, merchantId)
                .eq(MerchantMediaDO::getMediaType, mediaType));
    }

    default Long selectCountByStatus(Integer status) {
        return selectCount(MerchantMediaDO::getStatus, status);
    }

    default List<MerchantMediaDO> selectTopByMerchantAndType(Long merchantId, Integer mediaType, Integer limit) {
        return selectList(new LambdaQueryWrapperX<MerchantMediaDO>()
                .eq(MerchantMediaDO::getMerchantId, merchantId)
                .eq(MerchantMediaDO::getMediaType, mediaType)
                .eq(MerchantMediaDO::getStatus, MerchantMediaDO.Status.APPROVED)
                .orderByAsc(MerchantMediaDO::getSortOrder)
                .orderByDesc(MerchantMediaDO::getId)
                .last("LIMIT " + limit));
    }

}