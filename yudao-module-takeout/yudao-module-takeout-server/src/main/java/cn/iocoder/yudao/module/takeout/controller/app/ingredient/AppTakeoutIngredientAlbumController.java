package cn.iocoder.yudao.module.takeout.controller.app.ingredient;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.takeout.controller.app.album.AlbumConvert;
import cn.iocoder.yudao.module.takeout.controller.app.album.vo.AppAlbumRespVO;
import cn.iocoder.yudao.module.takeout.service.ingredient.IngredientAlbumService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 App - 每日食材相册")
@RestController
@RequestMapping("/takeout/ingredient-album")
@Validated
@PermitAll
public class AppTakeoutIngredientAlbumController {

    @Resource
    private IngredientAlbumService ingredientAlbumService;

    @GetMapping("/latest")
    @Operation(summary = "获取商家最新每日食材快照")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    public CommonResult<AppAlbumRespVO> getLatest(@RequestParam("merchantId") Long merchantId) {
        return success(AlbumConvert.fromIngredient(ingredientAlbumService.getLatest(merchantId)));
    }

}
