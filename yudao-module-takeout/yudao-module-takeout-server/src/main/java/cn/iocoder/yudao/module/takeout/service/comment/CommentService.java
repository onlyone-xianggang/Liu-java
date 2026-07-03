package cn.iocoder.yudao.module.takeout.service.comment;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.app.comment.vo.AppCommentCreateReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.comment.CommentDO;

public interface CommentService {

    Long createComment(Long userId, AppCommentCreateReqVO reqVO);

    PageResult<CommentDO> getCommentPageByDishId(Long dishId, Integer pageNo, Integer pageSize);

}
