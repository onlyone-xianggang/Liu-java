package cn.iocoder.yudao.module.takeout.dal.mysql.cuisine;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.admin.cuisine.vo.CuisineCategoryPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.cuisine.CuisineCategoryDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 菜系字典 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface CuisineCategoryMapper extends BaseMapperX<CuisineCategoryDO> {

    default PageResult<CuisineCategoryDO> selectPage(CuisineCategoryPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CuisineCategoryDO>()
                .likeIfPresent(CuisineCategoryDO::getName, reqVO.getName())
                .eqIfPresent(CuisineCategoryDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(CuisineCategoryDO::getCreateTime, reqVO.getCreateTime())
                .orderByAsc(CuisineCategoryDO::getSortOrder)
                .orderByDesc(CuisineCategoryDO::getId));
    }

    default List<CuisineCategoryDO> selectListByStatus(Integer status) {
        return selectList(new LambdaQueryWrapperX<CuisineCategoryDO>()
                .eq(CuisineCategoryDO::getStatus, status)
                .orderByAsc(CuisineCategoryDO::getSortOrder));
    }

    default CuisineCategoryDO selectByName(String name) {
        return selectOne(CuisineCategoryDO::getName, name);
    }

}