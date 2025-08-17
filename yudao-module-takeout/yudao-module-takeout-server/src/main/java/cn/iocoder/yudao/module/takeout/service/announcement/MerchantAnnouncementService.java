package cn.iocoder.yudao.module.takeout.service.announcement;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.announcement.vo.MerchantAnnouncementPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.announcement.vo.MerchantAnnouncementSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.announcement.MerchantAnnouncementDO;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 商家公告 Service 接口
 *
 * @author 芋道源码
 */
public interface MerchantAnnouncementService {

    /**
     * 创建商家公告
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createMerchantAnnouncement(@Valid MerchantAnnouncementSaveReqVO createReqVO);

    /**
     * 更新商家公告
     *
     * @param updateReqVO 更新信息
     */
    void updateMerchantAnnouncement(@Valid MerchantAnnouncementSaveReqVO updateReqVO);

    /**
     * 删除商家公告
     *
     * @param id 编号
     */
    void deleteMerchantAnnouncement(Long id);

    /**
     * 获得商家公告
     *
     * @param id 编号
     * @return 商家公告
     */
    MerchantAnnouncementDO getMerchantAnnouncement(Long id);

    /**
     * 获得商家公告分页
     *
     * @param pageReqVO 分页查询
     * @return 商家公告分页
     */
    PageResult<MerchantAnnouncementDO> getMerchantAnnouncementPage(MerchantAnnouncementPageReqVO pageReqVO);

    /**
     * 获得商家的公告列表
     *
     * @param merchantId 商家ID
     * @return 公告列表
     */
    List<MerchantAnnouncementDO> getMerchantAnnouncementListByMerchantId(Long merchantId);

    /**
     * 获得所有启用的公告列表
     *
     * @return 公告列表
     */
    List<MerchantAnnouncementDO> getActiveAnnouncementList();

    /**
     * 获得最新的几条启用公告
     *
     * @param limit 限制数量
     * @return 公告列表（按创建时间倒序）
     */
    List<MerchantAnnouncementDO> getLatestActiveAnnouncements(Integer limit);

    /**
     * 更新公告状态
     *
     * @param id 公告ID
     * @param status 状态（0禁用/1启用）
     */
    void updateAnnouncementStatus(Long id, Integer status);

    /**
     * 批量更新排序
     *
     * @param ids 公告ID列表
     * @param sortOrders 对应的排序值列表
     */
    void updateAnnouncementSort(List<Long> ids, List<Integer> sortOrders);

    /**
     * 校验商家公告是否存在
     *
     * @param id 编号
     */
    void validateMerchantAnnouncementExists(Long id);

}