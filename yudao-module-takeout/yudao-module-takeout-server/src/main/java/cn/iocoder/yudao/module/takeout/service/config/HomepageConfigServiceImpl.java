package cn.iocoder.yudao.module.takeout.service.config;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.config.vo.HomepageConfigPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.config.vo.HomepageConfigSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.config.HomepageConfigDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.config.HomepageConfigMapper;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.*;

/**
 * 首页配置 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class HomepageConfigServiceImpl implements HomepageConfigService {

    @Resource
    private HomepageConfigMapper homepageConfigMapper;

    @Resource
    private MerchantService merchantService;

    @Override
    public Long createHomepageConfig(@Valid HomepageConfigSaveReqVO createReqVO) {
        // 校验商家是否存在
        merchantService.validateMerchantExists(createReqVO.getMerchantId());
        // 校验配置数据格式
        String configDataJson = JSONUtil.toJsonStr(createReqVO.getConfigData());
        if (!validateConfigData(createReqVO.getConfigType(), configDataJson)) {
            throw new IllegalArgumentException("配置数据格式不正确");
        }

        // 插入
        HomepageConfigDO homepageConfig = HomepageConfigDO.builder()
                .merchantId(createReqVO.getMerchantId())
                .configType(createReqVO.getConfigType())
                .configData(createReqVO.getConfigData())
                .sortOrder(createReqVO.getSortOrder() != null ? createReqVO.getSortOrder() : 0)
                .status(createReqVO.getStatus())
                .build();
        homepageConfigMapper.insert(homepageConfig);
        // 返回
        return homepageConfig.getId();
    }

    @Override
    public void updateHomepageConfig(@Valid HomepageConfigSaveReqVO updateReqVO) {
        // 校验存在
        validateHomepageConfigExists(updateReqVO.getId());
        // 校验商家是否存在
        merchantService.validateMerchantExists(updateReqVO.getMerchantId());
        // 校验配置数据格式
        String configDataJson = JSONUtil.toJsonStr(updateReqVO.getConfigData());
        if (!validateConfigData(updateReqVO.getConfigType(), configDataJson)) {
            throw new IllegalArgumentException("配置数据格式不正确");
        }

        // 更新
        HomepageConfigDO updateObj = HomepageConfigDO.builder()
                .id(updateReqVO.getId())
                .merchantId(updateReqVO.getMerchantId())
                .configType(updateReqVO.getConfigType())
                .configData(updateReqVO.getConfigData())
                .sortOrder(updateReqVO.getSortOrder() != null ? updateReqVO.getSortOrder() : 0)
                .status(updateReqVO.getStatus())
                .build();
        homepageConfigMapper.updateById(updateObj);
    }

    @Override
    public void deleteHomepageConfig(Long id) {
        // 校验存在
        validateHomepageConfigExists(id);
        // 删除
        homepageConfigMapper.deleteById(id);
    }

    @Override
    public HomepageConfigDO getHomepageConfig(Long id) {
        return homepageConfigMapper.selectById(id);
    }

    @Override
    public PageResult<HomepageConfigDO> getHomepageConfigPage(HomepageConfigPageReqVO pageReqVO) {
        return homepageConfigMapper.selectPage(pageReqVO);
    }

    @Override
    public List<HomepageConfigDO> getHomepageConfigListByMerchantAndType(Long merchantId, Integer configType) {
        return homepageConfigMapper.selectListByMerchantIdAndType(merchantId, configType);
    }

    @Override
    public List<HomepageConfigDO> getActiveConfigsByType(Integer configType) {
        return homepageConfigMapper.selectActiveConfigsByType(configType);
    }

    @Override
    public Map<Integer, List<HomepageConfigDO>> getHomepageConfigMapByMerchant(Long merchantId) {
        List<HomepageConfigDO> configList = homepageConfigMapper.selectActiveConfigsByMerchant(merchantId);
        return configList.stream().collect(Collectors.groupingBy(HomepageConfigDO::getConfigType));
    }

    @Override
    public void updateConfigStatus(Long id, Integer status) {
        // 校验存在
        validateHomepageConfigExists(id);
        
        // 更新状态
        HomepageConfigDO updateObj = HomepageConfigDO.builder()
                .id(id)
                .status(status)
                .build();
        homepageConfigMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConfigSort(List<Long> ids, List<Integer> sortOrders) {
        if (ids.size() != sortOrders.size()) {
            throw new IllegalArgumentException("ID列表和排序值列表长度不一致");
        }

        // 批量更新排序
        for (int i = 0; i < ids.size(); i++) {
            Long id = ids.get(i);
            Integer sortOrder = sortOrders.get(i);
            
            // 校验存在
            validateHomepageConfigExists(id);
            
            // 更新排序
            HomepageConfigDO updateObj = HomepageConfigDO.builder()
                    .id(id)
                    .sortOrder(sortOrder)
                    .build();
            homepageConfigMapper.updateById(updateObj);
        }
    }

    @Override
    public void validateHomepageConfigExists(Long id) {
        if (homepageConfigMapper.selectById(id) == null) {
            throw exception(HOMEPAGE_CONFIG_NOT_EXISTS);
        }
    }

    @Override
    public boolean validateConfigData(Integer configType, String configData) {
        try {
            if (!JSONUtil.isTypeJSON(configData)) {
                return false;
            }

            JSONObject jsonObject = JSONUtil.parseObj(configData);
            
            // 根据配置类型验证数据结构
            switch (configType) {
                case 1: // 轮播图
                    return validateBannerConfig(jsonObject);
                case 2: // 精选菜系
                    return validateCuisineConfig(jsonObject);
                case 3: // 推荐商品
                    return validateProductConfig(jsonObject);
                case 4: // 活动配置
                    return validateActivityConfig(jsonObject);
                default:
                    return true; // 其他类型暂时不验证
            }
        } catch (Exception e) {
            log.warn("[validateConfigData] 配置数据格式验证失败", e);
            return false;
        }
    }

    /**
     * 验证轮播图配置
     */
    private boolean validateBannerConfig(JSONObject config) {
        JSONArray images = config.getJSONArray("images");
        if (images == null || images.isEmpty()) {
            return false;
        }
        
        for (int i = 0; i < images.size(); i++) {
            JSONObject image = images.getJSONObject(i);
            if (image.getStr("url") == null) {
                return false; // 图片URL必填
            }
        }
        return true;
    }

    /**
     * 验证精选菜系配置（兼容单条扁平字段与 cuisines 数组）
     */
    private boolean validateCuisineConfig(JSONObject config) {
        if (config.get("cuisineId") != null && config.getStr("name") != null) {
            return true;
        }
        JSONArray cuisines = config.getJSONArray("cuisines");
        if (cuisines == null || cuisines.isEmpty()) {
            return false;
        }
        
        for (int i = 0; i < cuisines.size(); i++) {
            JSONObject cuisine = cuisines.getJSONObject(i);
            if (cuisine.getLong("cuisineId") == null || cuisine.getStr("name") == null) {
                return false; // 菜系ID和名称必填
            }
        }
        return true;
    }

    /**
     * 验证推荐商品配置（兼容单条扁平字段与 products 数组）
     */
    private boolean validateProductConfig(JSONObject config) {
        if (config.get("dishId") != null && config.getStr("name") != null) {
            return true;
        }
        JSONArray products = config.getJSONArray("products");
        if (products == null || products.isEmpty()) {
            return false;
        }
        
        for (int i = 0; i < products.size(); i++) {
            JSONObject product = products.getJSONObject(i);
            if (product.getLong("dishId") == null || product.getStr("name") == null) {
                return false; // 菜品ID和名称必填
            }
        }
        return true;
    }

    /**
     * 验证活动配置
     */
    private boolean validateActivityConfig(JSONObject config) {
        String title = config.getStr("title");
        String description = config.getStr("description");
        return title != null && description != null; // 标题和描述必填
    }

    @Override
    public List<HomepageConfigDO> getHomepageConfigListByType(String configType) {
        // 将字符串类型转换为数字类型，根据业务规则映射
        Integer typeCode = switch (configType.toUpperCase()) {
            case "CAROUSEL" -> 1;    // 轮播图
            case "CUISINE" -> 2;     // 精选菜系
            case "PRODUCT" -> 3;     // 推荐商品
            case "ACTIVITY" -> 4;    // 活动配置
            default -> 0;            // 其他类型
        };
        
        return getActiveConfigsByType(typeCode);
    }

    /**
     * 将JSON字符串转换为Map
     */
    private Map<String, Object> parseConfigDataString(String configDataStr) {
        if (configDataStr == null || configDataStr.trim().isEmpty()) {
            return new java.util.HashMap<>();
        }
        
        try {
            // 使用hutool的JSON工具解析
            JSONObject jsonObject = JSONUtil.parseObj(configDataStr);
            return jsonObject.toBean(Map.class);
        } catch (Exception e) {
            log.warn("解析配置数据JSON失败: {}", configDataStr, e);
            // 返回空的Map作为默认值
            return new java.util.HashMap<>();
        }
    }

}