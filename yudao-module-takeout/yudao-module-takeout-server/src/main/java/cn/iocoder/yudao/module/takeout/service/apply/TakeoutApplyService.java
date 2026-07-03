package cn.iocoder.yudao.module.takeout.service.apply;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.app.apply.vo.AppDeliveryLocationApplyCreateReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.apply.vo.AppOrderDamageClaimCreateReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.apply.DeliveryLocationApplyDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.apply.OrderDamageClaimDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.apply.DeliveryLocationApplyMapper;
import cn.iocoder.yudao.module.takeout.dal.mysql.apply.OrderDamageClaimMapper;
import cn.iocoder.yudao.module.takeout.framework.staff.TakeoutMemberTypeHelper;
import cn.iocoder.yudao.module.takeout.service.order.OrderService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.ORDER_NOT_EXISTS;

@Service
@Validated
public class TakeoutApplyService {

    @Resource
    private DeliveryLocationApplyMapper deliveryLocationApplyMapper;
    @Resource
    private OrderDamageClaimMapper orderDamageClaimMapper;
    @Resource
    private OrderService orderService;
    @Resource
    private TakeoutMemberTypeHelper memberTypeHelper;

    public Long createDeliveryLocationApply(Long userId, AppDeliveryLocationApplyCreateReqVO reqVO) {
        DeliveryLocationApplyDO apply = BeanUtils.toBean(reqVO, DeliveryLocationApplyDO.class);
        apply.setUserId(userId);
        apply.setStatus(0);
        if (apply.getMerchantId() == null) {
            apply.setMerchantId(1L);
        }
        deliveryLocationApplyMapper.insert(apply);
        return apply.getId();
    }

    public List<DeliveryLocationApplyDO> getMyDeliveryLocationApplies(Long userId) {
        return deliveryLocationApplyMapper.selectListByUserId(userId);
    }

    public List<DeliveryLocationApplyDO> getDeliveryLocationAppliesForOwner(Long userId, Long merchantId, Integer status) {
        memberTypeHelper.requireOwner(userId);
        return deliveryLocationApplyMapper.selectListByMerchantId(merchantId, status);
    }

    @Transactional(rollbackFor = Exception.class)
    public void auditDeliveryLocationApply(Long userId, Long id, Integer status, String auditRemark) {
        memberTypeHelper.requireOwner(userId);
        DeliveryLocationApplyDO apply = deliveryLocationApplyMapper.selectById(id);
        if (apply == null) {
            throw exception(cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.DELIVERY_LOCATION_APPLY_NOT_EXISTS);
        }
        DeliveryLocationApplyDO update = new DeliveryLocationApplyDO();
        update.setId(id);
        update.setStatus(status);
        update.setAuditRemark(auditRemark);
        update.setAuditTime(java.time.LocalDateTime.now());
        deliveryLocationApplyMapper.updateById(update);
    }

    public Long createDamageClaim(Long userId, AppOrderDamageClaimCreateReqVO reqVO) {
        OrderDO order = orderService.getOrder(reqVO.getOrderId());
        if (order == null || !order.getUserId().equals(userId)) {
            throw exception(ORDER_NOT_EXISTS);
        }
        OrderDamageClaimDO claim = new OrderDamageClaimDO();
        claim.setOrderId(reqVO.getOrderId());
        claim.setUserId(userId);
        claim.setMerchantId(order.getMerchantId());
        claim.setDescription(reqVO.getDescription());
        claim.setImageUrls(reqVO.getImageUrls());
        claim.setClaimAmount(reqVO.getClaimAmount());
        claim.setStatus(0);
        orderDamageClaimMapper.insert(claim);
        return claim.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void auditDamageClaim(Long userId, Long id, Integer status, String auditRemark) {
        memberTypeHelper.requireOwner(userId);
        OrderDamageClaimDO claim = orderDamageClaimMapper.selectById(id);
        if (claim == null) {
            throw exception(cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.ORDER_DAMAGE_CLAIM_NOT_EXISTS);
        }
        OrderDamageClaimDO update = new OrderDamageClaimDO();
        update.setId(id);
        update.setStatus(status);
        update.setAuditRemark(auditRemark);
        orderDamageClaimMapper.updateById(update);
        // TODO: status=1 时对接 pay 模块微信退款
    }

}
