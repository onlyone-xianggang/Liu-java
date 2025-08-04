package cn.iocoder.yudao.module.takeout.controller.admin.config;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.config.vo.HomepageConfigPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.config.vo.HomepageConfigRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.config.vo.HomepageConfigSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.config.HomepageConfigDO;
import cn.iocoder.yudao.module.takeout.service.config.HomepageConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;

@Tag(name = "管理后台 - 首页配置")
@RestController
@RequestMapping("/takeout/homepage-config")
@Validated
public class HomepageConfigController {

    @Resource
    private HomepageConfigService homepageConfigService;

    @PostMapping("/create")
    @Operation(summary = "创建首页配置")
    @PreAuthorize("@ss.hasPermission('takeout:homepage-config:create')")
    public CommonResult<Long> createHomepageConfig(@Valid @RequestBody HomepageConfigSaveReqVO createReqVO) {
        return success(homepageConfigService.createHomepageConfig(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新首页配置")
    @PreAuthorize("@ss.hasPermission('takeout:homepage-config:update')")
    public CommonResult<Boolean> updateHomepageConfig(@Valid @RequestBody HomepageConfigSaveReqVO updateReqVO) {
        homepageConfigService.updateHomepageConfig(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除首页配置")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('takeout:homepage-config:delete')")
    public CommonResult<Boolean> deleteHomepageConfig(@RequestParam("id") Long id) {
        homepageConfigService.deleteHomepageConfig(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得首页配置")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:homepage-config:query')")
    public CommonResult<HomepageConfigRespVO> getHomepageConfig(@RequestParam("id") Long id) {
        HomepageConfigDO homepageConfig = homepageConfigService.getHomepageConfig(id);
        return success(BeanUtils.toBean(homepageConfig, HomepageConfigRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得首页配置分页")
    @PreAuthorize("@ss.hasPermission('takeout:homepage-config:query')")
    public CommonResult<PageResult<HomepageConfigRespVO>> getHomepageConfigPage(@Valid HomepageConfigPageReqVO pageReqVO) {
        PageResult<HomepageConfigDO> pageResult = homepageConfigService.getHomepageConfigPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, HomepageConfigRespVO.class));
    }

    @GetMapping("/list-by-merchant-type")
    @Operation(summary = "获得商家的指定类型配置列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @Parameter(name = "configType", description = "配置类型", example = "1")
    @PreAuthorize("@ss.hasPermission('takeout:homepage-config:query')")
    public CommonResult<List<HomepageConfigRespVO>> getConfigListByMerchantAndType(
            @RequestParam("merchantId") Long merchantId,
            @RequestParam(value = "configType", required = false) Integer configType) {
        List<HomepageConfigDO> list = homepageConfigService.getHomepageConfigListByMerchantAndType(merchantId, configType);
        return success(BeanUtils.toBean(list, HomepageConfigRespVO.class));
    }

    @GetMapping("/active-configs-by-type")
    @Operation(summary = "获得指定类型的所有有效配置")
    @Parameter(name = "configType", description = "配置类型", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('takeout:homepage-config:query')")
    public CommonResult<List<HomepageConfigRespVO>> getActiveConfigsByType(@RequestParam("configType") Integer configType) {
        List<HomepageConfigDO> list = homepageConfigService.getActiveConfigsByType(configType);
        return success(BeanUtils.toBean(list, HomepageConfigRespVO.class));
    }

    @GetMapping("/config-map-by-merchant")
    @Operation(summary = "获得商家的所有有效首页配置（按类型分组）")
    @Parameter(name = "merchantId", description = "商家ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('takeout:homepage-config:query')")
    public CommonResult<Map<Integer, List<HomepageConfigRespVO>>> getHomepageConfigMapByMerchant(@RequestParam("merchantId") Long merchantId) {
        Map<Integer, List<HomepageConfigDO>> configMap = homepageConfigService.getHomepageConfigMapByMerchant(merchantId);
        
        // 转换为响应VO
        Map<Integer, List<HomepageConfigRespVO>> respMap = configMap.entrySet().stream()
                .collect(java.util.stream.Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> BeanUtils.toBean(entry.getValue(), HomepageConfigRespVO.class)
                ));
        
        return success(respMap);
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新配置状态")
    @Parameter(name = "id", description = "配置ID", required = true, example = "1024")
    @Parameter(name = "status", description = "状态（0禁用/1启用）", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('takeout:homepage-config:update')")
    public CommonResult<Boolean> updateConfigStatus(@RequestParam("id") Long id,
                                                     @RequestParam("status") Integer status) {
        homepageConfigService.updateConfigStatus(id, status);
        return success(true);
    }

    @PutMapping("/update-sort")
    @Operation(summary = "批量更新排序")
    @PreAuthorize("@ss.hasPermission('takeout:homepage-config:update')")
    public CommonResult<Boolean> updateConfigSort(@RequestParam("ids") List<Long> ids,
                                                   @RequestParam("sortOrders") List<Integer> sortOrders) {
        homepageConfigService.updateConfigSort(ids, sortOrders);
        return success(true);
    }

    @PostMapping("/validate-config-data")
    @Operation(summary = "校验配置数据格式")
    @Parameter(name = "configType", description = "配置类型", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('takeout:homepage-config:create')")
    public CommonResult<Boolean> validateConfigData(@RequestParam("configType") Integer configType,
                                                     @RequestBody String configData) {
        boolean isValid = homepageConfigService.validateConfigData(configType, configData);
        return success(isValid);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出首页配置 Excel")
    @PreAuthorize("@ss.hasPermission('takeout:homepage-config:export')")
    public void exportHomepageConfigExcel(@Valid HomepageConfigPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<HomepageConfigDO> list = homepageConfigService.getHomepageConfigPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "首页配置.xls", "数据", HomepageConfigRespVO.class,
                        BeanUtils.toBean(list, HomepageConfigRespVO.class));
    }

}