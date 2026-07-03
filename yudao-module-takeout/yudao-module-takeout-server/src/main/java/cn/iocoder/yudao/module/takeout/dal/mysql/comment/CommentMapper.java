package cn.iocoder.yudao.module.takeout.dal.mysql.comment;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.takeout.dal.dataobject.comment.CommentDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommentMapper extends BaseMapperX<CommentDO> {

    default CommentDO selectByOrderIdAndOrderItemId(Long orderId, Long orderItemId) {
        return selectOne(new LambdaQueryWrapperX<CommentDO>()
                .eq(CommentDO::getOrderId, orderId)
                .eq(CommentDO::getOrderItemId, orderItemId));
    }

    default PageResult<CommentDO> selectPageByDishId(Long dishId, int pageNo, int pageSize) {
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(pageNo);
        pageParam.setPageSize(pageSize);
        return selectPage(pageParam, new LambdaQueryWrapperX<CommentDO>()
                .eq(CommentDO::getDishId, dishId)
                .orderByDesc(CommentDO::getId));
    }

}
