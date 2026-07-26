package cn.iocoder.yudao.module.takeout.service.merchant;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.merchant.vo.MerchantSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantDO;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 外卖商家 Service 接口
 *
 * @author 芋道源码
 */
public interface MerchantService {

    /**
     * 创建商家
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createMerchant(@Valid MerchantSaveReqVO createReqVO);

    /**
     * 更新商家
     *
     * @param updateReqVO 更新信息
     */
    void updateMerchant(@Valid MerchantSaveReqVO updateReqVO);

    /**
     * 删除商家
     *
     * @param id 编号
     */
    void deleteMerchant(Long id);

    /**
     * 获得商家
     *
     * @param id 编号
     * @return 商家
     */
    MerchantDO getMerchant(Long id);

    /**
     * 获得商家分页
     *
     * @param pageReqVO 分页查询
     * @return 商家分页
     */
    PageResult<MerchantDO> getMerchantPage(MerchantPageReqVO pageReqVO);

    /**
     * 获得商家列表，用于导出
     *
     * @param exportReqVO 查询条件
     * @return 商家列表
     */
    List<MerchantDO> getMerchantList(MerchantPageReqVO exportReqVO);

    /**
     * 获得所有商家列表
     *
     * @return 商家列表
     */
    List<MerchantDO> getMerchantList();

    /**
     * 校验商家是否存在
     *
     * @param id 商家编号
     */
    void validateMerchantExists(Long id);

    /**
     * 根据店主用户ID获取商家列表
     *
     * @param ownerUserId 店主用户ID
     * @return 商家列表
     */
    List<MerchantDO> getMerchantsByOwnerUserId(Long ownerUserId);

    /**
     * 校验当前会员是否为店铺店主（未绑定时 OWNER 可自动认领）
     *
     * @param merchantId 商家ID
     * @param userId 会员用户ID
     */
    void validateMerchantOwner(Long merchantId, Long userId);

    /**
     * 更新商家营业状态
     *
     * @param merchantId 商家ID
     * @param status 营业状态（1营业/0歇业）
     */
    void updateBusinessStatus(Long merchantId, Integer status);

}
