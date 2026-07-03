package cn.iocoder.yudao.module.takeout.controller.app.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "用户 App - 评价 Response VO")
@Data
public class AppCommentRespVO {

    private Long id;
    private Long orderId;
    private Long orderItemId;
    private Long userId;
    private Long dishId;
    private String dishName;
    private Integer rating;
    private String content;
    private List<String> images;
    private Integer isAnonymous;
    private String replyContent;
    private LocalDateTime replyTime;
    private Integer likeCount;
    private LocalDateTime createTime;

}
