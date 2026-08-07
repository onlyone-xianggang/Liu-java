package cn.iocoder.yudao.module.takeout.controller.app.ingredient;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.app.ingredient.vo.AppIngredientRespVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.ingredient.IngredientDO;
import cn.iocoder.yudao.module.takeout.service.ingredient.IngredientService;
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

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Deprecated
@Tag(name = "用户 App - 每日食材（已废弃）")
@RestController
@RequestMapping("/takeout/ingredient")
@Validated
@PermitAll
public class AppTakeoutIngredientController {

    @Resource
    private IngredientService ingredientService;

    @Deprecated
    @GetMapping("/list")
    @Operation(summary = "获得今日食材展示列表（已废弃，请用 /takeout/ingredient-album/latest）", deprecated = true)
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    public CommonResult<List<AppIngredientRespVO>> getIngredientList(@RequestParam("merchantId") Long merchantId) {
        List<IngredientDO> list = ingredientService.getTodayIngredientList(merchantId);
        return success(BeanUtils.toBean(list, AppIngredientRespVO.class));
    }

}
