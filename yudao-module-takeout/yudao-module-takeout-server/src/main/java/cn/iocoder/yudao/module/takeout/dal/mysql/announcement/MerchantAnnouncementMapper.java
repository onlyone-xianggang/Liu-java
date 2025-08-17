package cn.iocoder.yudao.module.takeout.dal.mysql.announcement;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.admin.announcement.vo.MerchantAnnouncementPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.announcement.MerchantAnnouncementDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 商家公告 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface MerchantAnnouncementMapper extends BaseMapperX<MerchantAnnouncementDO> {

    default PageResult<MerchantAnnouncementDO> selectPage(MerchantAnnouncementPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MerchantAnnouncementDO>()
                .eqIfPresent(MerchantAnnouncementDO::getMerchantId, reqVO.getMerchantId())
                .likeIfPresent(MerchantAnnouncementDO::getTitle, reqVO.getTitle())
                .eqIfPresent(MerchantAnnouncementDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(MerchantAnnouncementDO::getCreateTime, reqVO.getCreateTime())
                .orderByAsc(MerchantAnnouncementDO::getSortOrder)
                .orderByDesc(MerchantAnnouncementDO::getCreateTime));
    }

    default List<MerchantAnnouncementDO> selectListByMerchantId(Long merchantId) {
        return selectList(new LambdaQueryWrapperX<MerchantAnnouncementDO>()
                .eq(MerchantAnnouncementDO::getMerchantId, merchantId)
                .eq(MerchantAnnouncementDO::getStatus, 1) // 只查询启用的公告
                .orderByAsc(MerchantAnnouncementDO::getSortOrder)
                .orderByDesc(MerchantAnnouncementDO::getCreateTime));
    }

    default List<MerchantAnnouncementDO> selectActiveAnnouncements() {
        return selectList(new LambdaQueryWrapperX<MerchantAnnouncementDO>()
                .eq(MerchantAnnouncementDO::getStatus, 1) // 只查询启用的公告
                .orderByAsc(MerchantAnnouncementDO::getSortOrder)
                .orderByDesc(MerchantAnnouncementDO::getCreateTime));
    }

    default List<MerchantAnnouncementDO> selectLatestActiveAnnouncements(Integer limit) {
        return selectList(new LambdaQueryWrapperX<MerchantAnnouncementDO>()
                .eq(MerchantAnnouncementDO::getStatus, 1) // 只查询启用的公告
                .orderByDesc(MerchantAnnouncementDO::getCreateTime)
                .orderByAsc(MerchantAnnouncementDO::getSortOrder)
                .last(limit != null && limit > 0 ? "LIMIT " + limit : "LIMIT 10"));
    }

}