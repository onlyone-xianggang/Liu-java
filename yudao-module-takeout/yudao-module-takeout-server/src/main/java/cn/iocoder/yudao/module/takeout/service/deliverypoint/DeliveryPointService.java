package cn.iocoder.yudao.module.takeout.service.deliverypoint;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.deliverypoint.vo.DeliveryPointPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.deliverypoint.vo.DeliveryPointSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.deliverypoint.DeliveryPointDO;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 外卖取餐点 Service 接口
 *
 * @author 芋道源码
 */
public interface DeliveryPointService {

    /**
     * 创建取餐点
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDeliveryPoint(@Valid DeliveryPointSaveReqVO createReqVO);

    /**
     * 更新取餐点
     *
     * @param updateReqVO 更新信息
     */
    void updateDeliveryPoint(@Valid DeliveryPointSaveReqVO updateReqVO);

    /**
     * 删除取餐点
     *
     * @param id 编号
     */
    void deleteDeliveryPoint(Long id);

    /**
     * 获得取餐点
     *
     * @param id 编号
     * @return 取餐点
     */
    DeliveryPointDO getDeliveryPoint(Long id);

    /**
     * 获得取餐点分页
     *
     * @param pageReqVO 分页查询
     * @return 取餐点分页
     */
    PageResult<DeliveryPointDO> getDeliveryPointPage(DeliveryPointPageReqVO pageReqVO);

    /**
     * 获得取餐点列表，用于导出
     *
     * @param exportReqVO 查询条件
     * @return 取餐点列表
     */
    List<DeliveryPointDO> getDeliveryPointList(DeliveryPointPageReqVO exportReqVO);

    /**
     * 获得所有取餐点列表
     *
     * @return 取餐点列表
     */
    List<DeliveryPointDO> getDeliveryPointList();

    /**
     * 获得商家的取餐点列表
     *
     * @param merchantId 商家ID
     * @return 取餐点列表
     */
    List<DeliveryPointDO> getDeliveryPointListByMerchantId(Long merchantId);

    /**
     * 校验取餐点是否存在
     *
     * @param id 取餐点编号
     */
    void validateDeliveryPointExists(Long id);

    /**
     * 校验取餐点可用于下单（存在、启用、归属商家）
     *
     * @param merchantId 商家 ID
     * @param deliveryPointId 取餐点 ID
     * @return 取餐点
     */
    DeliveryPointDO validateDeliveryPointForOrder(Long merchantId, Long deliveryPointId);

    /**
     * 校验取餐点当前是否在营业时段
     */
    void validateDeliveryPointOpen(DeliveryPointDO deliveryPoint);

}
