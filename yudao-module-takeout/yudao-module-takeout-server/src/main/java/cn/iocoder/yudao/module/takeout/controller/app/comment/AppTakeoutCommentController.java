package cn.iocoder.yudao.module.takeout.controller.app.comment;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.app.comment.vo.AppCommentCreateReqVO;
import cn.iocoder.yudao.module.takeout.controller.app.comment.vo.AppCommentRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.comment.CommentDO;
import cn.iocoder.yudao.module.takeout.service.comment.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 外卖评价")
@RestController
@RequestMapping("/takeout/comment")
@Validated
public class AppTakeoutCommentController {

    @Resource
    private CommentService commentService;

    @PostMapping("/create")
    @Operation(summary = "创建评价")
    public CommonResult<Long> createComment(@Valid @RequestBody AppCommentCreateReqVO reqVO) {
        return success(commentService.createComment(getLoginUserId(), reqVO));
    }

    @GetMapping("/page-by-dish")
    @Operation(summary = "按菜品分页查询评价")
    @PermitAll
    public CommonResult<PageResult<AppCommentRespVO>> getCommentPageByDish(
            @RequestParam("dishId") Long dishId,
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        PageResult<CommentDO> page = commentService.getCommentPageByDishId(dishId, pageNo, pageSize);
        return success(BeanUtils.toBean(page, AppCommentRespVO.class));
    }

}
