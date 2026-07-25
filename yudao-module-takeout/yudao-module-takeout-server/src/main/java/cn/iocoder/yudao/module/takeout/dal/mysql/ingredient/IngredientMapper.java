package cn.iocoder.yudao.module.takeout.dal.mysql.ingredient;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.admin.ingredient.vo.IngredientPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.ingredient.IngredientDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface IngredientMapper extends BaseMapperX<IngredientDO> {

    default PageResult<IngredientDO> selectPage(IngredientPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<IngredientDO>()
                .eqIfPresent(IngredientDO::getMerchantId, reqVO.getMerchantId())
                .likeIfPresent(IngredientDO::getDescription, reqVO.getDescription())
                .eqIfPresent(IngredientDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(IngredientDO::getPhotoDate, reqVO.getPhotoDate())
                .betweenIfPresent(IngredientDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(IngredientDO::getPhotoDate)
                .orderByAsc(IngredientDO::getSortOrder)
                .orderByDesc(IngredientDO::getId));
    }

    default List<IngredientDO> selectListByMerchantId(Long merchantId) {
        return selectList(new LambdaQueryWrapperX<IngredientDO>()
                .eq(IngredientDO::getMerchantId, merchantId)
                .orderByDesc(IngredientDO::getPhotoDate)
                .orderByAsc(IngredientDO::getSortOrder)
                .orderByDesc(IngredientDO::getId));
    }

    /**
     * 首页展示：仅返回今日创建且启用的食材
     */
    default List<IngredientDO> selectTodayCreatedList(Long merchantId) {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();
        return selectList(new LambdaQueryWrapperX<IngredientDO>()
                .eq(IngredientDO::getMerchantId, merchantId)
                .eq(IngredientDO::getStatus, 1)
                .ge(IngredientDO::getCreateTime, start)
                .lt(IngredientDO::getCreateTime, end)
                .orderByAsc(IngredientDO::getSortOrder)
                .orderByDesc(IngredientDO::getId));
    }

}
