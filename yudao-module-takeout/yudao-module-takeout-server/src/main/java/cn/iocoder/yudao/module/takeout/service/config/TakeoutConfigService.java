package cn.iocoder.yudao.module.takeout.service.config;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.config.vo.TakeoutConfigPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.config.vo.TakeoutConfigSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.config.TakeoutConfigDO;

import jakarta.validation.Valid;

public interface TakeoutConfigService {

    String getConfigValue(Long merchantId, String configKey);

    String getConfigValueWithFallback(Long merchantId, String configKey);

    Long createTakeoutConfig(@Valid TakeoutConfigSaveReqVO createReqVO);

    void updateTakeoutConfig(@Valid TakeoutConfigSaveReqVO updateReqVO);

    void deleteTakeoutConfig(Long id);

    TakeoutConfigDO getTakeoutConfig(Long id);

    PageResult<TakeoutConfigDO> getTakeoutConfigPage(TakeoutConfigPageReqVO pageReqVO);

    TakeoutConfigDO getTakeoutConfigByMerchantAndKey(Long merchantId, String configKey);

    Long saveTakeoutConfigByKey(@Valid TakeoutConfigSaveReqVO saveReqVO);

}
