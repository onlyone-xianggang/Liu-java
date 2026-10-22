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

import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.math.BigDecimal;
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
        normalizeCreateReq(createReqVO);
        merchantService.validateMerchantExists(createReqVO.getMerchantId());
        validateDeliveryPointNameUnique(createReqVO.getMerchantId(), null, createReqVO.getPointName());
        DeliveryPointDO deliveryPoint = BeanUtils.toBean(createReqVO, DeliveryPointDO.class);
        deliveryPointMapper.insert(deliveryPoint);
        return deliveryPoint.getId();
    }

    @Override
    public void updateDeliveryPoint(@Valid DeliveryPointSaveReqVO updateReqVO) {
        validateDeliveryPointExists(updateReqVO.getId());
        merchantService.validateMerchantExists(updateReqVO.getMerchantId());
        normalizeUpdateReq(updateReqVO);
        if (StrUtil.isNotBlank(updateReqVO.getPointName())) {
            validateDeliveryPointNameUnique(updateReqVO.getMerchantId(), updateReqVO.getId(), updateReqVO.getPointName());
        }
        DeliveryPointDO updateObj = BeanUtils.toBean(updateReqVO, DeliveryPointDO.class);
        deliveryPointMapper.updateById(updateObj);
    }

    /**
     * 创建：只强制详细地址 + 照片；省市区/经纬度不再要求前端联动填写。
     */
    private void normalizeCreateReq(DeliveryPointSaveReqVO req) {
        if (StrUtil.isBlank(req.getAddressDetail())) {
            throw exception(DELIVERY_POINT_ADDRESS_REQUIRED);
        }
        req.setAddressDetail(req.getAddressDetail().trim());
        if (req.getSceneImages() == null || req.getSceneImages().isEmpty()
                || req.getSceneImages().stream().noneMatch(StrUtil::isNotBlank)) {
            throw exception(DELIVERY_POINT_IMAGE_REQUIRED);
        }
        if (StrUtil.isBlank(req.getPointName())) {
            String name = req.getAddressDetail();
            req.setPointName(name.length() > 50 ? name.substring(0, 50) : name);
        }
        if (req.getProvince() == null) {
            req.setProvince("");
        }
        if (req.getCity() == null) {
            req.setCity("");
        }
        if (req.getDistrict() == null) {
            req.setDistrict("");
        }
        if (req.getLatitude() == null) {
            req.setLatitude(BigDecimal.ZERO);
        }
        if (req.getLongitude() == null) {
            req.setLongitude(BigDecimal.ZERO);
        }
        if (req.getStatus() == null) {
            req.setStatus(1);
        }
        if (req.getSortOrder() == null) {
            req.setSortOrder(0);
        }
    }

    private void normalizeUpdateReq(DeliveryPointSaveReqVO req) {
        if (StrUtil.isNotBlank(req.getAddressDetail())) {
            req.setAddressDetail(req.getAddressDetail().trim());
        }
        if (req.getStatus() == null) {
            req.setStatus(1);
        }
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
