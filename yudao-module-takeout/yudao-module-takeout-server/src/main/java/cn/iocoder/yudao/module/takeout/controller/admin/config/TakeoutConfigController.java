package cn.iocoder.yudao.module.takeout.controller.admin.config;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.config.vo.TakeoutConfigPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.config.vo.TakeoutConfigRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.config.vo.TakeoutConfigSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.config.TakeoutConfigDO;
import cn.iocoder.yudao.module.takeout.service.config.TakeoutConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 店铺配置")
@RestController
@RequestMapping("/takeout/shop-config")
@Validated
public class TakeoutConfigController {

    @Resource
    private TakeoutConfigService takeoutConfigService;

    @PostMapping("/create")
    @Operation(summary = "创建店铺配置")
    @PreAuthorize("@ss.hasPermission('takeout:shop-config:create')")
    public CommonResult<Long> createTakeoutConfig(@Valid @RequestBody TakeoutConfigSaveReqVO createReqVO) {
        return success(takeoutConfigService.createTakeoutConfig(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新店铺配置")
    @PreAuthorize("@ss.hasPermission('takeout:shop-config:update')")
    public CommonResult<Boolean> updateTakeoutConfig(@Valid @RequestBody TakeoutConfigSaveReqVO updateReqVO) {
        takeoutConfigService.updateTakeoutConfig(updateReqVO);
        return success(true);
    }

    @PutMapping("/save-by-key")
    @Operation(summary = "按配置键保存（存在则更新）")
    @PreAuthorize("@ss.hasPermission('takeout:shop-config:update')")
    public CommonResult<Long> saveTakeoutConfigByKey(@Valid @RequestBody TakeoutConfigSaveReqVO saveReqVO) {
        return success(takeoutConfigService.saveTakeoutConfigByKey(saveReqVO));
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除店铺配置")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('takeout:shop-config:delete')")
    public CommonResult<Boolean> deleteTakeoutConfig(@RequestParam("id") Long id) {
        takeoutConfigService.deleteTakeoutConfig(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得店铺配置")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('takeout:shop-config:query')")
    public CommonResult<TakeoutConfigRespVO> getTakeoutConfig(@RequestParam("id") Long id) {
        TakeoutConfigDO config = takeoutConfigService.getTakeoutConfig(id);
        return success(BeanUtils.toBean(config, TakeoutConfigRespVO.class));
    }

    @GetMapping("/get-by-key")
    @Operation(summary = "按商家与配置键获得配置")
    @PreAuthorize("@ss.hasPermission('takeout:shop-config:query')")
    public CommonResult<TakeoutConfigRespVO> getTakeoutConfigByKey(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam("configKey") String configKey) {
        TakeoutConfigDO config = takeoutConfigService.getTakeoutConfigByMerchantAndKey(merchantId, configKey);
        return success(BeanUtils.toBean(config, TakeoutConfigRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得店铺配置分页")
    @PreAuthorize("@ss.hasPermission('takeout:shop-config:query')")
    public CommonResult<PageResult<TakeoutConfigRespVO>> getTakeoutConfigPage(@Valid TakeoutConfigPageReqVO pageReqVO) {
        PageResult<TakeoutConfigDO> pageResult = takeoutConfigService.getTakeoutConfigPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, TakeoutConfigRespVO.class));
    }

}
