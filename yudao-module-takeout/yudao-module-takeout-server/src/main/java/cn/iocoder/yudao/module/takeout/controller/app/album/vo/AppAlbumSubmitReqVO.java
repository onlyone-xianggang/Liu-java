package cn.iocoder.yudao.module.takeout.controller.app.album.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "用户 App - 食材/环境相册提交 Request VO")
@Data
public class AppAlbumSubmitReqVO {

    @Schema(description = "商家ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;

    @Schema(description = "标题列表", requiredMode = Schema.RequiredMode.REQUIRED, example = "[\"可乐\",\"豆腐\"]")
    @NotEmpty(message = "标题列表不能为空")
    private List<String> title;

    @Schema(description = "图片URL列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "图片列表不能为空")
    private List<String> img;

}
