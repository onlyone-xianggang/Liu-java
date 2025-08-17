package cn.iocoder.yudao.module.takeout.service.config;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.config.vo.HomepageConfigPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.config.vo.HomepageConfigSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.config.HomepageConfigDO;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 首页配置 Service 接口
 *
 * @author 芋道源码
 */
public interface HomepageConfigService {

    /**
     * 创建首页配置
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createHomepageConfig(@Valid HomepageConfigSaveReqVO createReqVO);

    /**
     * 更新首页配置
     *
     * @param updateReqVO 更新信息
     */
    void updateHomepageConfig(@Valid HomepageConfigSaveReqVO updateReqVO);

    /**
     * 删除首页配置
     *
     * @param id 编号
     */
    void deleteHomepageConfig(Long id);

    /**
     * 获得首页配置
     *
     * @param id 编号
     * @return 首页配置
     */
    HomepageConfigDO getHomepageConfig(Long id);

    /**
     * 获得首页配置分页
     *
     * @param pageReqVO 分页查询
     * @return 首页配置分页
     */
    PageResult<HomepageConfigDO> getHomepageConfigPage(HomepageConfigPageReqVO pageReqVO);

    /**
     * 获得商家的指定类型配置列表
     *
     * @param merchantId 商家ID
     * @param configType 配置类型
     * @return 配置列表
     */
    List<HomepageConfigDO> getHomepageConfigListByMerchantAndType(Long merchantId, Integer configType);

    /**
     * 获得指定类型的所有有效配置
     *
     * @param configType 配置类型
     * @return 配置列表
     */
    List<HomepageConfigDO> getActiveConfigsByType(Integer configType);

    /**
     * 获得商家的所有有效首页配置（按类型分组）
     *
     * @param merchantId 商家ID
     * @return 按配置类型分组的配置数据
     */
    Map<Integer, List<HomepageConfigDO>> getHomepageConfigMapByMerchant(Long merchantId);

    /**
     * 更新配置状态
     *
     * @param id 配置ID
     * @param status 状态（0禁用/1启用）
     */
    void updateConfigStatus(Long id, Integer status);

    /**
     * 批量更新排序
     *
     * @param ids 配置ID列表
     * @param sortOrders 对应的排序值列表
     */
    void updateConfigSort(List<Long> ids, List<Integer> sortOrders);

    /**
     * 校验首页配置是否存在
     *
     * @param id 编号
     */
    void validateHomepageConfigExists(Long id);

    /**
     * 校验配置数据格式
     *
     * @param configType 配置类型
     * @param configData 配置数据JSON
     * @return 是否有效
     */
    boolean validateConfigData(Integer configType, String configData);

    /**
     * 获得指定类型的配置列表（按类型和字符串标识查询，兼容方法）
     *
     * @param configType 配置类型标识字符串
     * @return 配置列表
     */
    List<HomepageConfigDO> getHomepageConfigListByType(String configType);

}