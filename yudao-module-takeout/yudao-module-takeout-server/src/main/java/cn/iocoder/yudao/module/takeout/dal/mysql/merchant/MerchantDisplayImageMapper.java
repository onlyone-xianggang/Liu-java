package cn.iocoder.yudao.module.takeout.dal.mysql.merchant;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.takeout.dal.dataobject.merchant.MerchantDisplayImageDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 商家展示图片 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface MerchantDisplayImageMapper extends BaseMapperX<MerchantDisplayImageDO> {

    /**
     * 根据商家ID查询展示图片列表
     */
    default List<MerchantDisplayImageDO> selectListByMerchantId(Long merchantId) {
        return selectList(MerchantDisplayImageDO::getMerchantId, merchantId);
    }

    /**
     * 根据商家ID和状态查询展示图片列表
     */
    default List<MerchantDisplayImageDO> selectListByMerchantIdAndStatus(Long merchantId, Integer status) {
        return selectList(new cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX<MerchantDisplayImageDO>()
                .eq(MerchantDisplayImageDO::getMerchantId, merchantId)
                .eq(MerchantDisplayImageDO::getStatus, status)
                .orderByAsc(MerchantDisplayImageDO::getSortOrder));
    }

}
