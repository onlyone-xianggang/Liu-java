package cn.iocoder.yudao.module.takeout.dal.mysql.points;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.controller.app.points.vo.AppPointsLogPageReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.points.PointsLogDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PointsLogMapper extends BaseMapperX<PointsLogDO> {

    default PageResult<PointsLogDO> selectPageByUser(Long userId, AppPointsLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<PointsLogDO>()
                .eq(PointsLogDO::getUserId, userId)
                .eqIfPresent(PointsLogDO::getType, reqVO.getType())
                .orderByDesc(PointsLogDO::getId));
    }

    default Integer selectSumByUserAndType(Long userId, Integer type) {
        return selectList(new LambdaQueryWrapperX<PointsLogDO>()
                .eq(PointsLogDO::getUserId, userId)
                .eq(PointsLogDO::getType, type))
                .stream().mapToInt(PointsLogDO::getPoints).sum();
    }

    default PointsLogDO selectByOrderIdAndSource(Long orderId, String source) {
        return selectOne(new LambdaQueryWrapperX<PointsLogDO>()
                .eq(PointsLogDO::getRelatedOrderId, orderId)
                .eq(PointsLogDO::getSource, source));
    }

}
