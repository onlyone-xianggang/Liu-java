package cn.iocoder.yudao.module.member.controller.app.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "用户 APP - 校验用户是否注册 Resp VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppAuthCheckRegRespVO {
    @Schema(description = "是否已注册")
    private Boolean isRegistered;
    @Schema(description = "是否已注册")
    private Boolean exists;
    @Schema(description = "手机号")
    private String mobile;
    @Schema(description = "是否可以注册")
    private Boolean canRegister;
}
