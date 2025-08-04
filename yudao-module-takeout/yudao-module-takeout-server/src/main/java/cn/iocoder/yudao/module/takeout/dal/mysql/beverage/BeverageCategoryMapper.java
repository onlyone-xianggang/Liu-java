package cn.iocoder.yudao.module.takeout.dal.mysql.beverage;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.admin.beverage.vo.BeverageCategoryPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.beverage.BeverageCategoryDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 饮品分类字典 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface BeverageCategoryMapper extends BaseMapperX<BeverageCategoryDO> {

    default PageResult<BeverageCategoryDO> selectPage(BeverageCategoryPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BeverageCategoryDO>()
                .likeIfPresent(BeverageCategoryDO::getName, reqVO.getName())
                .eqIfPresent(BeverageCategoryDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(BeverageCategoryDO::getCreateTime, reqVO.getCreateTime())
                .orderByAsc(BeverageCategoryDO::getSortOrder)
                .orderByDesc(BeverageCategoryDO::getId));
    }

    default List<BeverageCategoryDO> selectListByStatus(Integer status) {
        return selectList(new LambdaQueryWrapperX<BeverageCategoryDO>()
                .eq(BeverageCategoryDO::getStatus, status)
                .orderByAsc(BeverageCategoryDO::getSortOrder));
    }

    default BeverageCategoryDO selectByName(String name) {
        return selectOne(BeverageCategoryDO::getName, name);
    }

}