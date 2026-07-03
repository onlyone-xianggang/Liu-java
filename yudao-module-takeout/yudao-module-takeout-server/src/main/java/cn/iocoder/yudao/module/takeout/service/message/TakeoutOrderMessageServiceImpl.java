package cn.iocoder.yudao.module.takeout.service.message;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.module.system.api.notify.NotifyMessageSendApi;
import cn.iocoder.yudao.module.system.api.notify.dto.NotifySendSingleToUserReqDTO;
import cn.iocoder.yudao.module.system.api.social.SocialClientApi;
import cn.iocoder.yudao.module.system.api.social.dto.SocialWxaSubscribeMessageSendReqDTO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.order.OrderDO;
import cn.iocoder.yudao.module.takeout.framework.order.config.TakeoutOrderProperties;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class TakeoutOrderMessageServiceImpl implements TakeoutOrderMessageService {

    @Resource
    private NotifyMessageSendApi notifyMessageSendApi;

    @Resource
    private SocialClientApi socialClientApi;

    @Resource
    private TakeoutOrderProperties takeoutOrderProperties;

    @Override
    public void sendOrderReadyMessage(OrderDO order) {
        if (order == null) {
            return;
        }
        Map<String, Object> params = baseParams(order);
        params.put("pickupAddress", order.getPickupAddress() != null ? order.getPickupAddress() : "");
        params.put("pickupCode", order.getPickupCode() != null ? order.getPickupCode() : "");
        if (Boolean.TRUE.equals(takeoutOrderProperties.getNotifyEnabled())) {
            sendNotifyQuietly(order.getUserId(), takeoutOrderProperties.getNotifyTemplateOrderReady(), params);
        }
        sendWxaOrderReadyQuietly(order);
    }

    @Override
    public void sendPickupRemindMessage(OrderDO order) {
        if (order == null) {
            return;
        }
        Map<String, Object> params = baseParams(order);
        if (Boolean.TRUE.equals(takeoutOrderProperties.getNotifyEnabled())) {
            sendNotifyQuietly(order.getUserId(), takeoutOrderProperties.getNotifyTemplatePickupRemind(), params);
        }
        sendWxaPickupRemindQuietly(order);
    }

    private Map<String, Object> baseParams(OrderDO order) {
        Map<String, Object> params = new HashMap<>(4);
        params.put("orderNo", order.getOrderNo());
        params.put("expectedDate", order.getExpectedDate() != null ? order.getExpectedDate().toString() : "");
        params.put("mealTypeName", order.getMealType() != null && order.getMealType() == 2 ? "晚餐" : "午餐");
        return params;
    }

    private void sendNotifyQuietly(Long userId, String templateCode, Map<String, Object> params) {
        if (userId == null || templateCode == null || templateCode.isBlank()) {
            return;
        }
        try {
            notifyMessageSendApi.sendSingleMessageToMember(new NotifySendSingleToUserReqDTO()
                    .setUserId(userId)
                    .setTemplateCode(templateCode)
                    .setTemplateParams(params)).checkError();
            log.info("[sendNotify][userId={}, template={}]", userId, templateCode);
        } catch (Exception ex) {
            log.warn("[sendNotify][userId={}, template={}] 发送失败: {}", userId, templateCode, ex.getMessage());
        }
    }

    private void sendWxaOrderReadyQuietly(OrderDO order) {
        if (!Boolean.TRUE.equals(takeoutOrderProperties.getWxaSubscribeEnabled())) {
            return;
        }
        String templateTitle = takeoutOrderProperties.getWxaSubscribeTemplateTitleOrderReady();
        if (StrUtil.isBlank(templateTitle)) {
            return;
        }
        String mealTypeName = order.getMealType() != null && order.getMealType() == 2 ? "晚餐" : "午餐";
        String expectedDate = order.getExpectedDate() != null ? order.getExpectedDate().toString() : "";
        sendWxaQuietly(order.getUserId(), templateTitle, new SocialWxaSubscribeMessageSendReqDTO()
                .setUserId(order.getUserId())
                .setUserType(UserTypeEnum.MEMBER.getValue())
                .setTemplateTitle(templateTitle)
                .setPage(takeoutOrderProperties.getWxaSubscribePage())
                .addMessage("character_string1", StrUtil.blankToDefault(order.getOrderNo(), "-"))
                .addMessage("thing2", StrUtil.blankToDefault(order.getPickupAddress(), "-"))
                .addMessage("character_string6", StrUtil.blankToDefault(order.getPickupCode(), "-"))
                .addMessage("date3", expectedDate)
                .addMessage("phrase4", "待取餐")
                .addMessage("thing5", mealTypeName));
    }

    private void sendWxaPickupRemindQuietly(OrderDO order) {
        if (!Boolean.TRUE.equals(takeoutOrderProperties.getWxaSubscribeEnabled())) {
            return;
        }
        String templateTitle = takeoutOrderProperties.getWxaSubscribeTemplateTitlePickupRemind();
        if (StrUtil.isBlank(templateTitle)) {
            return;
        }
        String mealTypeName = order.getMealType() != null && order.getMealType() == 2 ? "晚餐" : "午餐";
        sendWxaQuietly(order.getUserId(), templateTitle, new SocialWxaSubscribeMessageSendReqDTO()
                .setUserId(order.getUserId())
                .setUserType(UserTypeEnum.MEMBER.getValue())
                .setTemplateTitle(templateTitle)
                .setPage(takeoutOrderProperties.getWxaSubscribePage())
                .addMessage("character_string1", StrUtil.blankToDefault(order.getOrderNo(), "-"))
                .addMessage("thing2", StrUtil.blankToDefault(order.getPickupAddress(), "-"))
                .addMessage("date3", order.getExpectedDate() != null ? order.getExpectedDate().toString() : "")
                .addMessage("thing4", "请尽快取餐")
                .addMessage("thing5", mealTypeName));
    }

    private void sendWxaQuietly(Long userId, String templateTitle, SocialWxaSubscribeMessageSendReqDTO reqDTO) {
        if (userId == null) {
            return;
        }
        try {
            socialClientApi.sendWxaSubscribeMessage(reqDTO).checkError();
            log.info("[sendWxaSubscribe][userId={}, template={}]", userId, templateTitle);
        } catch (Exception ex) {
            log.warn("[sendWxaSubscribe][userId={}, template={}] 发送失败: {}", userId, templateTitle, ex.getMessage());
        }
    }

}
