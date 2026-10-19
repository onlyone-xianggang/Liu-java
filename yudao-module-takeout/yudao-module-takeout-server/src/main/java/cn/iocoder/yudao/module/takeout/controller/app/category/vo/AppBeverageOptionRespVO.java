package cn.iocoder.yudao.module.takeout.controller.app.category.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "用户 App - 内置饮品选项（名称 + 规格）")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppBeverageOptionRespVO {

    @Schema(description = "饮品ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Long id;

    @Schema(description = "饮品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "可口可乐")
    private String label;

    @Schema(description = "可选规格", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> children;

}
