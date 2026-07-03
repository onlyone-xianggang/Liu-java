package cn.iocoder.yudao.module.takeout.controller.admin.weekmenu;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.weekmenu.vo.WeekMenuPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.weekmenu.vo.WeekMenuRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.weekmenu.vo.WeekMenuSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.weekmenu.WeekMenuDO;
import cn.iocoder.yudao.module.takeout.service.weekmenu.WeekMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 周菜谱")
@RestController
@RequestMapping("/takeout/week-menu")
@Validated
public class WeekMenuController {

    @Resource
    private WeekMenuService weekMenuService;

    @PostMapping("/create")
    @Operation(summary = "创建周菜谱")
    @PreAuthorize("@ss.hasPermission('takeout:week-menu:create')")
    public CommonResult<Long> createWeekMenu(@Valid @RequestBody WeekMenuSaveReqVO createReqVO) {
        return success(weekMenuService.createWeekMenu(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新周菜谱")
    @PreAuthorize("@ss.hasPermission('takeout:week-menu:update')")
    public CommonResult<Boolean> updateWeekMenu(@Valid @RequestBody WeekMenuSaveReqVO updateReqVO) {
        weekMenuService.updateWeekMenu(updateReqVO);
        return success(true);
    }

    @PutMapping("/save")
    @Operation(summary = "保存周菜谱（按商家+星期 upsert）")
    @PreAuthorize("@ss.hasPermission('takeout:week-menu:update')")
    public CommonResult<Long> saveWeekMenu(@Valid @RequestBody WeekMenuSaveReqVO saveReqVO) {
        return success(weekMenuService.saveWeekMenu(saveReqVO));
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除周菜谱")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('takeout:week-menu:delete')")
    public CommonResult<Boolean> deleteWeekMenu(@RequestParam("id") Long id) {
        weekMenuService.deleteWeekMenu(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得周菜谱")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('takeout:week-menu:query')")
    public CommonResult<WeekMenuRespVO> getWeekMenu(@RequestParam("id") Long id) {
        return success(weekMenuService.getWeekMenuResp(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得周菜谱分页")
    @PreAuthorize("@ss.hasPermission('takeout:week-menu:query')")
    public CommonResult<PageResult<WeekMenuRespVO>> getWeekMenuPage(@Valid WeekMenuPageReqVO pageReqVO) {
        PageResult<WeekMenuDO> pageResult = weekMenuService.getWeekMenuPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, WeekMenuRespVO.class, weekMenuService::fillDishIds));
    }

    @GetMapping("/list-by-merchant")
    @Operation(summary = "获得商家的周菜谱列表")
    @Parameter(name = "merchantId", description = "商家ID", required = true)
    @PreAuthorize("@ss.hasPermission('takeout:week-menu:query')")
    public CommonResult<List<WeekMenuRespVO>> getWeekMenuListByMerchant(@RequestParam("merchantId") Long merchantId) {
        return success(weekMenuService.getWeekMenuRespListByMerchantId(merchantId));
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新周菜谱状态")
    @PreAuthorize("@ss.hasPermission('takeout:week-menu:update')")
    public CommonResult<Boolean> updateWeekMenuStatus(@RequestParam("id") Long id,
                                                    @RequestParam("status") Integer status) {
        weekMenuService.updateWeekMenuStatus(id, status);
        return success(true);
    }

}
