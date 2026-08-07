package cn.iocoder.yudao.module.takeout.controller.app.album.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "用户 App - 食材/环境相册快照 Response VO")
@Data
public class AppAlbumRespVO {

    @Schema(description = "快照ID")
    private Long id;

    @Schema(description = "商家ID")
    private Long merchantId;

    @Schema(description = "标题列表")
    private List<String> title;

    @Schema(description = "图片URL列表")
    private List<String> img;

    @Schema(description = "创建时间", example = "2026-08-07 23:30:15")
    private String createTime;

}
