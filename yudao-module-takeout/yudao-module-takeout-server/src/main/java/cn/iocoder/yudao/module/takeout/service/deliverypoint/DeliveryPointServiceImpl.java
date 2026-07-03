package cn.iocoder.yudao.module.takeout.service.deliverypoint;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.deliverypoint.vo.DeliveryPointPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.deliverypoint.vo.DeliveryPointSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.deliverypoint.DeliveryPointDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.deliverypoint.DeliveryPointMapper;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import cn.iocoder.yudao.module.takeout.util.DeliveryPointOpenHoursUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.*;

/**
 * 外卖取餐点 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class DeliveryPointServiceImpl implements DeliveryPointService {

    @Resource
    private DeliveryPointMapper deliveryPointMapper;

    @Resource
    private MerchantService merchantService;

    @Override
    public Long createDeliveryPoint(@Valid DeliveryPointSaveReqVO createReqVO) {
        // 校验商家存在
        merchantService.validateMerchantExists(createReqVO.getMerchantId());
        // 校验取餐点名称唯一
        validateDeliveryPointNameUnique(createReqVO.getMerchantId(), null, createReqVO.getPointName());
        
        // 插入
        DeliveryPointDO deliveryPoint = BeanUtils.toBean(createReqVO, DeliveryPointDO.class);
        deliveryPointMapper.insert(deliveryPoint);
        // 返回
        return deliveryPoint.getId();
    }

    @Override
    public void updateDeliveryPoint(@Valid DeliveryPointSaveReqVO updateReqVO) {
        // 校验存在
        validateDeliveryPointExists(updateReqVO.getId());
        // 校验商家存在
        merchantService.validateMerchantExists(updateReqVO.getMerchantId());
        // 校验取餐点名称唯一
        validateDeliveryPointNameUnique(updateReqVO.getMerchantId(), updateReqVO.getId(), updateReqVO.getPointName());
        
        // 更新
        DeliveryPointDO updateObj = BeanUtils.toBean(updateReqVO, DeliveryPointDO.class);
        deliveryPointMapper.updateById(updateObj);
    }

    @Override
    public void deleteDeliveryPoint(Long id) {
        // 校验存在
        validateDeliveryPointExists(id);
        // 删除
        deliveryPointMapper.deleteById(id);
    }

    private void validateDeliveryPointNameUnique(Long merchantId, Long id, String pointName) {
        DeliveryPointDO deliveryPoint = deliveryPointMapper.selectByMerchantIdAndName(merchantId, pointName);
        if (deliveryPoint == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的取餐点
        if (id == null) {
            throw exception(DELIVERY_POINT_NAME_DUPLICATE);
        }
        if (!deliveryPoint.getId().equals(id)) {
            throw exception(DELIVERY_POINT_NAME_DUPLICATE);
        }
    }

    @Override
    public void validateDeliveryPointExists(Long id) {
        if (deliveryPointMapper.selectById(id) == null) {
            throw exception(DELIVERY_POINT_NOT_EXISTS);
        }
    }

    @Override
    public DeliveryPointDO getDeliveryPoint(Long id) {
        return deliveryPointMapper.selectById(id);
    }

    @Override
    public PageResult<DeliveryPointDO> getDeliveryPointPage(DeliveryPointPageReqVO pageReqVO) {
        return deliveryPointMapper.selectPage(pageReqVO);
    }

    @Override
    public List<DeliveryPointDO> getDeliveryPointList(DeliveryPointPageReqVO exportReqVO) {
        return deliveryPointMapper.selectPage(exportReqVO).getList();
    }

    @Override
    public List<DeliveryPointDO> getDeliveryPointList() {
        return deliveryPointMapper.selectList();
    }

    @Override
    public List<DeliveryPointDO> getDeliveryPointListByMerchantId(Long merchantId) {
        return deliveryPointMapper.selectListByMerchantId(merchantId);
    }

    @Override
    public DeliveryPointDO validateDeliveryPointForOrder(Long merchantId, Long deliveryPointId) {
        if (deliveryPointId == null) {
            throw exception(DELIVERY_POINT_REQUIRED);
        }
        DeliveryPointDO point = deliveryPointMapper.selectById(deliveryPointId);
        if (point == null) {
            throw exception(DELIVERY_POINT_NOT_EXISTS);
        }
        if (point.getStatus() == null || point.getStatus() != 1) {
            throw exception(DELIVERY_POINT_DISABLED);
        }
        if (merchantId != null && point.getMerchantId() != null && !merchantId.equals(point.getMerchantId())) {
            throw exception(DELIVERY_POINT_MERCHANT_MISMATCH);
        }
        // 下单时段由 MerchantSchedule 规则校验；取餐点 openHours 仅表示取餐窗口，不应阻止提前预订
        return point;
    }

    @Override
    public void validateDeliveryPointOpen(DeliveryPointDO deliveryPoint) {
        if (deliveryPoint == null) {
            return;
        }
        if (!DeliveryPointOpenHoursUtils.isOpenNow(deliveryPoint.getOpenHours())) {
            throw exception(DELIVERY_POINT_NOT_OPEN);
        }
    }

}
