package cn.iocoder.yudao.module.takeout.controller.app.shopenv;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.takeout.controller.app.album.AlbumConvert;
import cn.iocoder.yudao.module.takeout.controller.app.album.vo.AppAlbumRespVO;
import cn.iocoder.yudao.module.takeout.service.shopenv.ShopEnvAlbumService;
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

@Tag(name = "用户 App - 店铺环境相册")
@RestController
@RequestMapping("/takeout/shop-env-album")
@Validated
@PermitAll
public class AppTakeoutShopEnvAlbumController {

    @Resource
    private ShopEnvAlbumService shopEnvAlbumService;

    @GetMapping("/latest")
    @Operation(summary = "获取商家最新店铺环境快照")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    public CommonResult<AppAlbumRespVO> getLatest(@RequestParam("merchantId") Long merchantId) {
        return success(AlbumConvert.fromShopEnv(shopEnvAlbumService.getLatest(merchantId)));
    }

}
