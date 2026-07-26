package cn.iocoder.yudao.module.takeout.service.apply;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.app.apply.vo.AppDeliveryLocationApplyCreateReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.apply.vo.AppOrderDamageClaimCreateReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.apply.DeliveryLocationApplyDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.apply.OrderDamageClaimDO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.apply.DeliveryLocationApplyMapper;
import cn.iocoder.yudao.module.takeout.dal.mysql.apply.OrderDamageClaimMapper;
import cn.hutool.core.net.NetUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.module.pay.api.refund.PayRefundApi;
import cn.iocoder.yudao.module.pay.api.refund.dto.PayRefundCreateReqDTO;
import cn.iocoder.yudao.module.takeout.framework.order.config.TakeoutOrderProperties;
import cn.iocoder.yudao.module.takeout.framework.staff.TakeoutMemberTypeHelper;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import cn.iocoder.yudao.module.takeout.service.order.OrderService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.getClientIP;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.ORDER_NOT_EXISTS;

@Service
@Validated
@Slf4j
public class TakeoutApplyService {

    @Resource
    private DeliveryLocationApplyMapper deliveryLocationApplyMapper;
    @Resource
    private OrderDamageClaimMapper orderDamageClaimMapper;
    @Resource
    private OrderService orderService;
    @Resource
    private TakeoutMemberTypeHelper memberTypeHelper;
    @Resource
    private MerchantService merchantService;
    @Resource
    private PayRefundApi payRefundApi;
    @Resource
    private TakeoutOrderProperties takeoutOrderProperties;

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
        merchantService.validateMerchantOwner(merchantId, userId);
        return deliveryLocationApplyMapper.selectListByMerchantId(merchantId, status);
    }

    @Transactional(rollbackFor = Exception.class)
    public void auditDeliveryLocationApply(Long userId, Long id, Integer status, String auditRemark) {
        memberTypeHelper.requireOwner(userId);
        DeliveryLocationApplyDO apply = deliveryLocationApplyMapper.selectById(id);
        if (apply == null) {
            throw exception(cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.DELIVERY_LOCATION_APPLY_NOT_EXISTS);
        }
        merchantService.validateMerchantOwner(apply.getMerchantId(), userId);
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
        merchantService.validateMerchantOwner(claim.getMerchantId(), userId);
        OrderDamageClaimDO update = new OrderDamageClaimDO();
        update.setId(id);
        update.setStatus(status);
        update.setAuditRemark(auditRemark);
        orderDamageClaimMapper.updateById(update);
        // 审核通过：按索赔金额发起退款
        if (Integer.valueOf(1).equals(status)
                && claim.getClaimAmount() != null
                && claim.getClaimAmount() > 0) {
            OrderDO order = orderService.getOrder(claim.getOrderId());
            if (order == null || order.getPayOrderId() == null) {
                log.warn("餐损退款跳过：订单或支付单不存在 claimId={}, orderId={}", id, claim.getOrderId());
                return;
            }
            int refundPrice = Math.min(claim.getClaimAmount(),
                    order.getTotalAmount() != null ? order.getTotalAmount() : claim.getClaimAmount());
            payRefundApi.createRefund(new PayRefundCreateReqDTO()
                    .setAppKey(takeoutOrderProperties.getPayAppKey())
                    .setUserIp(StrUtil.blankToDefault(getClientIP(), NetUtil.getLocalhostStr()))
                    .setUserId(order.getUserId())
                    .setUserType(UserTypeEnum.MEMBER.getValue())
                    .setMerchantOrderId(String.valueOf(order.getId()))
                    .setMerchantRefundId("takeout-damage-" + id)
                    .setReason(StrUtil.maxLength(
                            StrUtil.blankToDefault(auditRemark, "餐损索赔退款"), 128))
                    .setPrice(refundPrice)).checkError();
            log.info("餐损退款已发起：claimId={}, orderId={}, amount={}", id, order.getId(), refundPrice);
        }
    }

}
