package cn.iocoder.yudao.module.takeout.service.announcement;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.announcement.vo.MerchantAnnouncementPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.announcement.vo.MerchantAnnouncementSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.announcement.MerchantAnnouncementDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.announcement.MerchantAnnouncementMapper;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.*;

/**
 * 商家公告 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class MerchantAnnouncementServiceImpl implements MerchantAnnouncementService {

    @Resource
    private MerchantAnnouncementMapper merchantAnnouncementMapper;

    @Resource
    private MerchantService merchantService;

    @Override
    public Long createMerchantAnnouncement(@Valid MerchantAnnouncementSaveReqVO createReqVO) {
        // 校验商家是否存在
        merchantService.validateMerchantExists(createReqVO.getMerchantId());

        // 插入
        MerchantAnnouncementDO merchantAnnouncement = MerchantAnnouncementDO.builder()
                .merchantId(createReqVO.getMerchantId())
                .title(createReqVO.getTitle())
                .content(createReqVO.getContent())
                .imageUrl(createReqVO.getImageUrl())
                .status(createReqVO.getStatus())
                .sortOrder(createReqVO.getSortOrder() != null ? createReqVO.getSortOrder() : 0)
                .build();
        merchantAnnouncementMapper.insert(merchantAnnouncement);
        // 返回
        return merchantAnnouncement.getId();
    }

    @Override
    public void updateMerchantAnnouncement(@Valid MerchantAnnouncementSaveReqVO updateReqVO) {
        // 校验存在
        validateMerchantAnnouncementExists(updateReqVO.getId());
        // 校验商家是否存在
        merchantService.validateMerchantExists(updateReqVO.getMerchantId());

        // 更新
        MerchantAnnouncementDO updateObj = MerchantAnnouncementDO.builder()
                .id(updateReqVO.getId())
                .merchantId(updateReqVO.getMerchantId())
                .title(updateReqVO.getTitle())
                .content(updateReqVO.getContent())
                .imageUrl(updateReqVO.getImageUrl())
                .status(updateReqVO.getStatus())
                .sortOrder(updateReqVO.getSortOrder() != null ? updateReqVO.getSortOrder() : 0)
                .build();
        merchantAnnouncementMapper.updateById(updateObj);
    }

    @Override
    public void deleteMerchantAnnouncement(Long id) {
        // 校验存在
        validateMerchantAnnouncementExists(id);
        // 删除
        merchantAnnouncementMapper.deleteById(id);
    }

    @Override
    public MerchantAnnouncementDO getMerchantAnnouncement(Long id) {
        return merchantAnnouncementMapper.selectById(id);
    }

    @Override
    public PageResult<MerchantAnnouncementDO> getMerchantAnnouncementPage(MerchantAnnouncementPageReqVO pageReqVO) {
        return merchantAnnouncementMapper.selectPage(pageReqVO);
    }

    @Override
    public List<MerchantAnnouncementDO> getMerchantAnnouncementListByMerchantId(Long merchantId) {
        return merchantAnnouncementMapper.selectListByMerchantId(merchantId);
    }

    @Override
    public List<MerchantAnnouncementDO> getActiveAnnouncementList() {
        return merchantAnnouncementMapper.selectActiveAnnouncements();
    }

    @Override
    public List<MerchantAnnouncementDO> getLatestActiveAnnouncements(Integer limit) {
        return merchantAnnouncementMapper.selectLatestActiveAnnouncements(limit);
    }

    @Override
    public void updateAnnouncementStatus(Long id, Integer status) {
        // 校验存在
        validateMerchantAnnouncementExists(id);
        
        // 更新状态
        MerchantAnnouncementDO updateObj = MerchantAnnouncementDO.builder()
                .id(id)
                .status(status)
                .build();
        merchantAnnouncementMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAnnouncementSort(List<Long> ids, List<Integer> sortOrders) {
        if (ids.size() != sortOrders.size()) {
            throw new IllegalArgumentException("ID列表和排序值列表长度不一致");
        }

        // 批量更新排序
        for (int i = 0; i < ids.size(); i++) {
            Long id = ids.get(i);
            Integer sortOrder = sortOrders.get(i);
            
            // 校验存在
            validateMerchantAnnouncementExists(id);
            
            // 更新排序
            MerchantAnnouncementDO updateObj = MerchantAnnouncementDO.builder()
                    .id(id)
                    .sortOrder(sortOrder)
                    .build();
            merchantAnnouncementMapper.updateById(updateObj);
        }
    }

    @Override
    public void validateMerchantAnnouncementExists(Long id) {
        if (merchantAnnouncementMapper.selectById(id) == null) {
            throw exception(MERCHANT_ANNOUNCEMENT_NOT_EXISTS);
        }
    }

}