package cn.iocoder.yudao.module.takeout.service.config;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.config.vo.TakeoutConfigPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.config.vo.TakeoutConfigSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.config.TakeoutConfigDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.config.TakeoutConfigMapper;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.CONFIG_NOT_EXISTS;

@Service
@Validated
public class TakeoutConfigServiceImpl implements TakeoutConfigService {

    private static final long PLATFORM_MERCHANT_ID = 0L;

    @Resource
    private TakeoutConfigMapper takeoutConfigMapper;

    @Resource
    private MerchantService merchantService;

    @Override
    public String getConfigValue(Long merchantId, String configKey) {
        TakeoutConfigDO config = takeoutConfigMapper.selectByMerchantIdAndKey(merchantId, configKey);
        return config != null ? config.getConfigValue() : null;
    }

    @Override
    public String getConfigValueWithFallback(Long merchantId, String configKey) {
        String value = getConfigValue(merchantId, configKey);
        if (value != null && !value.isBlank()) {
            return value;
        }
        return getConfigValue(PLATFORM_MERCHANT_ID, configKey);
    }

    @Override
    public Long createTakeoutConfig(@Valid TakeoutConfigSaveReqVO createReqVO) {
        if (createReqVO.getMerchantId() > 0) {
            merchantService.validateMerchantExists(createReqVO.getMerchantId());
        }
        validateMerchantConfigKeyUnique(createReqVO.getMerchantId(), createReqVO.getConfigKey(), null);

        TakeoutConfigDO config = TakeoutConfigDO.builder()
                .merchantId(createReqVO.getMerchantId())
                .configKey(createReqVO.getConfigKey())
                .configValue(createReqVO.getConfigValue())
                .type(createReqVO.getType() != null ? createReqVO.getType() : 1)
                .status(createReqVO.getStatus())
                .build();
        takeoutConfigMapper.insert(config);
        return config.getId();
    }

    @Override
    public void updateTakeoutConfig(@Valid TakeoutConfigSaveReqVO updateReqVO) {
        validateTakeoutConfigExists(updateReqVO.getId());
        if (updateReqVO.getMerchantId() > 0) {
            merchantService.validateMerchantExists(updateReqVO.getMerchantId());
        }
        validateMerchantConfigKeyUnique(updateReqVO.getMerchantId(), updateReqVO.getConfigKey(), updateReqVO.getId());

        TakeoutConfigDO updateObj = TakeoutConfigDO.builder()
                .id(updateReqVO.getId())
                .merchantId(updateReqVO.getMerchantId())
                .configKey(updateReqVO.getConfigKey())
                .configValue(updateReqVO.getConfigValue())
                .type(updateReqVO.getType() != null ? updateReqVO.getType() : 1)
                .status(updateReqVO.getStatus())
                .build();
        takeoutConfigMapper.updateById(updateObj);
    }

    @Override
    public void deleteTakeoutConfig(Long id) {
        validateTakeoutConfigExists(id);
        takeoutConfigMapper.deleteById(id);
    }

    @Override
    public TakeoutConfigDO getTakeoutConfig(Long id) {
        return takeoutConfigMapper.selectById(id);
    }

    @Override
    public PageResult<TakeoutConfigDO> getTakeoutConfigPage(TakeoutConfigPageReqVO pageReqVO) {
        return takeoutConfigMapper.selectPage(pageReqVO);
    }

    @Override
    public TakeoutConfigDO getTakeoutConfigByMerchantAndKey(Long merchantId, String configKey) {
        return takeoutConfigMapper.selectByMerchantIdAndKeyIgnoreStatus(merchantId, configKey);
    }

    @Override
    public Long saveTakeoutConfigByKey(@Valid TakeoutConfigSaveReqVO saveReqVO) {
        TakeoutConfigDO existing = takeoutConfigMapper.selectByMerchantIdAndKeyIgnoreStatus(
                saveReqVO.getMerchantId(), saveReqVO.getConfigKey());
        if (existing == null) {
            return createTakeoutConfig(saveReqVO);
        }
        saveReqVO.setId(existing.getId());
        updateTakeoutConfig(saveReqVO);
        return existing.getId();
    }

    private void validateTakeoutConfigExists(Long id) {
        if (takeoutConfigMapper.selectById(id) == null) {
            throw exception(CONFIG_NOT_EXISTS);
        }
    }

    private void validateMerchantConfigKeyUnique(Long merchantId, String configKey, Long excludeId) {
        TakeoutConfigDO existing = takeoutConfigMapper.selectByMerchantIdAndKeyIgnoreStatus(merchantId, configKey);
        if (existing != null && (excludeId == null || !existing.getId().equals(excludeId))) {
            throw new IllegalArgumentException("该商家已存在相同配置键");
        }
    }

}
