package cn.iocoder.yudao.module.takeout.service.comment;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.app.comment.vo.AppCommentCreateReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.comment.CommentDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.comment.CommentMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.COMMENT_EXISTS;

@Service
@Validated
@Slf4j
public class CommentServiceImpl implements CommentService {

    @Resource
    private CommentMapper commentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createComment(Long userId, AppCommentCreateReqVO reqVO) {
        CommentDO exists = commentMapper.selectByOrderIdAndOrderItemId(reqVO.getOrderId(), reqVO.getOrderItemId());
        if (exists != null) {
            throw exception(COMMENT_EXISTS);
        }
        CommentDO comment = CommentDO.builder()
                .orderId(reqVO.getOrderId())
                .orderItemId(reqVO.getOrderItemId())
                .userId(userId)
                .dishId(reqVO.getDishId())
                .dishName(reqVO.getDishName())
                .rating(reqVO.getRating())
                .content(reqVO.getContent())
                .images(reqVO.getImages())
                .isAnonymous(reqVO.getIsAnonymous() != null ? reqVO.getIsAnonymous() : 0)
                .likeCount(0)
                .build();
        commentMapper.insert(comment);
        return comment.getId();
    }

    @Override
    public PageResult<CommentDO> getCommentPageByDishId(Long dishId, Integer pageNo, Integer pageSize) {
        return commentMapper.selectPageByDishId(dishId, pageNo, pageSize);
    }

}
