package cn.iocoder.yudao.module.takeout.dal.mysql.dish;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.admin.dish.vo.DishPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.dish.DishDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 外卖菜品 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface DishMapper extends BaseMapperX<DishDO> {

    default PageResult<DishDO> selectPage(DishPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DishDO>()
                .eqIfPresent(DishDO::getMerchantId, reqVO.getMerchantId())
                .eqIfPresent(DishDO::getLunchBoxId, reqVO.getLunchBoxId())
                .eqIfPresent(DishDO::getMerchantCuisineId, reqVO.getMerchantCuisineId())
                .eqIfPresent(DishDO::getBeverageCategoryId, reqVO.getBeverageCategoryId())
                .likeIfPresent(DishDO::getName, reqVO.getName())
                .eqIfPresent(DishDO::getStatus, reqVO.getStatus())
                .eqIfPresent(DishDO::getCategory, reqVO.getCategory())
                .eqIfPresent(DishDO::getSalesCycle, reqVO.getSalesCycle())
                .betweenIfPresent(DishDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(DishDO::getId));
    }

    default List<DishDO> selectListByMerchantId(Long merchantId) {
        return selectList(new LambdaQueryWrapperX<DishDO>()
                .eq(DishDO::getMerchantId, merchantId)
                .eq(DishDO::getStatus, 1) // 只查询上架的
                .orderByAsc(DishDO::getCategory)
                .orderByDesc(DishDO::getMonthlySales));
    }

    default List<DishDO> selectListByMerchantIdAndLunchBoxId(Long merchantId, Long lunchBoxId) {
        return selectList(new LambdaQueryWrapperX<DishDO>()
                .eq(DishDO::getMerchantId, merchantId)
                .eq(DishDO::getLunchBoxId, lunchBoxId)
                .eq(DishDO::getStatus, 1)
                .orderByAsc(DishDO::getSortOrder)
                .orderByDesc(DishDO::getId));
    }

    default List<DishDO> selectAllByMerchantIdAndLunchBoxId(Long merchantId, Long lunchBoxId) {
        return selectList(new LambdaQueryWrapperX<DishDO>()
                .eq(DishDO::getMerchantId, merchantId)
                .eqIfPresent(DishDO::getLunchBoxId, lunchBoxId)
                .orderByAsc(DishDO::getSortOrder)
                .orderByDesc(DishDO::getId));
    }

    default List<DishDO> selectListByMerchantCuisineId(Long merchantCuisineId) {
        return selectList(new LambdaQueryWrapperX<DishDO>()
                .eq(DishDO::getMerchantCuisineId, merchantCuisineId)
                .eq(DishDO::getStatus, 1)
                .orderByDesc(DishDO::getMonthlySales));
    }

    default List<DishDO> selectRecommendedList(Long merchantId, Integer limit) {
        return selectList(new LambdaQueryWrapperX<DishDO>()
                .eq(DishDO::getMerchantId, merchantId)
                .eq(DishDO::getStatus, 1)
                .eq(DishDO::getIsRecommend, 1)
                .orderByDesc(DishDO::getRating)
                .orderByDesc(DishDO::getMonthlySales)
                .last("LIMIT " + limit));
    }

    default DishDO selectByMerchantIdAndName(Long merchantId, String name) {
        return selectList(new LambdaQueryWrapperX<DishDO>()
                .eq(DishDO::getMerchantId, merchantId)
                .eq(DishDO::getName, name)
                .isNull(DishDO::getLunchBoxId)
                .ne(DishDO::getProductType, 2)
                .last("LIMIT 1")).stream().findFirst().orElse(null);
    }

    default DishDO selectBeverageByMerchantIdAndNameAndSpec(Long merchantId, Long lunchBoxId, String name,
                                                             String beverageSpecification) {
        LambdaQueryWrapperX<DishDO> wrapper = new LambdaQueryWrapperX<DishDO>()
                .eq(DishDO::getMerchantId, merchantId)
                .eq(DishDO::getName, name)
                .eq(DishDO::getProductType, 2);
        if (lunchBoxId == null) {
            wrapper.isNull(DishDO::getLunchBoxId);
        } else {
            wrapper.eq(DishDO::getLunchBoxId, lunchBoxId);
        }
        if (beverageSpecification == null || beverageSpecification.isBlank()) {
            wrapper.and(w -> w.isNull(DishDO::getBeverageSpecification).or().eq(DishDO::getBeverageSpecification, ""));
        } else {
            wrapper.eq(DishDO::getBeverageSpecification, beverageSpecification);
        }
        wrapper.last("LIMIT 1");
        return selectList(wrapper).stream().findFirst().orElse(null);
    }

    default DishDO selectByMerchantIdAndLunchBoxIdAndName(Long merchantId, Long lunchBoxId, String name) {
        return selectList(new LambdaQueryWrapperX<DishDO>()
                .eq(DishDO::getMerchantId, merchantId)
                .eq(DishDO::getLunchBoxId, lunchBoxId)
                .eq(DishDO::getName, name)
                .ne(DishDO::getProductType, 2)
                .last("LIMIT 1")).stream().findFirst().orElse(null);
    }

    default Long selectCountByMerchantId(Long merchantId) {
        return selectCount(DishDO::getMerchantId, merchantId);
    }

    /**
     * 查询全局推荐菜品列表（不限制商家）
     *
     * @param limit 限制数量
     * @return 推荐菜品列表
     */
    default List<DishDO> selectGlobalRecommendedList(Integer limit) {
        return selectList(new LambdaQueryWrapperX<DishDO>()
                .eq(DishDO::getStatus, 1)
                .eq(DishDO::getIsRecommend, 1)
                .orderByDesc(DishDO::getRating)
                .orderByDesc(DishDO::getMonthlySales)
                .last("LIMIT " + limit));
    }

}