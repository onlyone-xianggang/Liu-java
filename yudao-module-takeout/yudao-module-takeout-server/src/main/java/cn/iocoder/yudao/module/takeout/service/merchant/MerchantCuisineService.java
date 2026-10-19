package cn.iocoder.yudao.module.takeout.service.merchant;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantCuisinePageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantCuisineSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantCuisineDO;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 商家菜系关联 Service 接口
 *
 * @author 芋道源码
 */
public interface MerchantCuisineService {

    /**
     * 创建商家菜系关联
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createMerchantCuisine(@Valid MerchantCuisineSaveReqVO createReqVO);

    /**
     * 更新商家菜系关联
     *
     * @param updateReqVO 更新信息
     */
    void updateMerchantCuisine(@Valid MerchantCuisineSaveReqVO updateReqVO);

    /**
     * 删除商家菜系关联
     *
     * @param id 编号
     */
    void deleteMerchantCuisine(Long id);

    /**
     * 获得商家菜系关联
     *
     * @param id 编号
     * @return 商家菜系关联
     */
    MerchantCuisineDO getMerchantCuisine(Long id);

    /**
     * 解析商家菜系：优先按主键 id；找不到再按本店自定义 cuisineId 查找。
     * <p>
     * 兼容前端把创建菜系时填写的 cuisineId 当作 merchantCuisineId 传入。
     *
     * @param merchantId 商家ID
     * @param cuisineRef 商家菜系主键 id，或本店自定义 cuisineId
     * @return 商家菜系；不存在返回 null
     */
    MerchantCuisineDO resolveMerchantCuisine(Long merchantId, Long cuisineRef);

    /**
     * 按本店菜系名称查找（名称在店内唯一）。
     */
    MerchantCuisineDO getMerchantCuisineByName(Long merchantId, String name);

    /**
     * 获得商家菜系关联分页
     *
     * @param pageReqVO 分页查询
     * @return 商家菜系关联分页
     */
    PageResult<MerchantCuisineDO> getMerchantCuisinePage(MerchantCuisinePageReqVO pageReqVO);

    /**
     * 获得商家菜系关联列表，用于导出
     *
     * @param exportReqVO 查询条件
     * @return 商家菜系关联列表
     */
    List<MerchantCuisineDO> getMerchantCuisineList(MerchantCuisinePageReqVO exportReqVO);

    /**
     * 获得商家的菜系列表
     *
     * @param merchantId 商家ID
     * @return 商家菜系列表
     */
    List<MerchantCuisineDO> getMerchantCuisineListByMerchantId(Long merchantId);

    /**
     * 获得商家的菜系列表（店主管理，含停用）
     */
    List<MerchantCuisineDO> getMerchantCuisineManageListByMerchantId(Long merchantId);

    /**
     * 批量添加商家菜系
     *
     * @param merchantId 商家ID
     * @param cuisineIds 菜系ID列表
     */
    void batchCreateMerchantCuisines(Long merchantId, List<Long> cuisineIds);

    /**
     * 校验商家菜系关联是否存在
     *
     * @param id 商家菜系关联编号
     */
    void validateMerchantCuisineExists(Long id);

}