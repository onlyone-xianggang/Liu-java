package cn.iocoder.yudao.module.takeout.service.lunchbox;

import cn.iocoder.yudao.module.takeout.controller.app.shopkeeper.vo.AppShopkeeperLunchBoxSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.lunchbox.LunchBoxDO;

import java.util.List;

public interface LunchBoxService {

    Long createLunchBox(AppShopkeeperLunchBoxSaveReqVO createReqVO);

    void updateLunchBox(AppShopkeeperLunchBoxSaveReqVO updateReqVO);

    void updateLunchBoxStatus(Long id, Integer status);

    void deleteLunchBox(Long id);

    LunchBoxDO getLunchBox(Long id);

    /**
     * 校验餐盒存在、归属商家，且启用（用户侧）
     */
    LunchBoxDO validateEnabledLunchBox(Long merchantId, Long lunchBoxId);

    /**
     * 校验餐盒存在且归属商家（店主侧，不校验启停）
     */
    LunchBoxDO validateLunchBoxOwned(Long merchantId, Long lunchBoxId);

    List<LunchBoxDO> getEnabledListByMerchantId(Long merchantId);

    List<LunchBoxDO> getListByMerchantId(Long merchantId);

}
