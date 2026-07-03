package cn.iocoder.yudao.module.takeout.service.weekmenu;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.takeout.controller.admin.weekmenu.vo.WeekMenuPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.weekmenu.vo.WeekMenuRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.weekmenu.vo.WeekMenuSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.weekmenu.WeekMenuDO;
import cn.iocoder.yudao.module.takeout.dal.mysql.weekmenu.WeekMenuMapper;
import cn.iocoder.yudao.module.takeout.service.merchant.MerchantService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.WEEK_MENU_DAY_EXISTS;
import static cn.iocoder.yudao.module.takeout.enums.ErrorCodeConstants.WEEK_MENU_NOT_EXISTS;

@Service
@Validated
public class WeekMenuServiceImpl implements WeekMenuService {

    @Resource
    private WeekMenuMapper weekMenuMapper;
    @Resource
    private MerchantService merchantService;

    @Override
    public List<WeekMenuDO> getWeekMenuListByMerchantId(Long merchantId) {
        return weekMenuMapper.selectListByMerchantId(merchantId);
    }

    @Override
    public Long createWeekMenu(WeekMenuSaveReqVO createReqVO) {
        merchantService.validateMerchantExists(createReqVO.getMerchantId());
        validateDayNotExists(createReqVO.getMerchantId(), createReqVO.getDayOfWeek(), null);
        WeekMenuDO weekMenu = buildWeekMenuDO(createReqVO);
        weekMenuMapper.insert(weekMenu);
        return weekMenu.getId();
    }

    @Override
    public void updateWeekMenu(WeekMenuSaveReqVO updateReqVO) {
        validateExists(updateReqVO.getId());
        merchantService.validateMerchantExists(updateReqVO.getMerchantId());
        validateDayNotExists(updateReqVO.getMerchantId(), updateReqVO.getDayOfWeek(), updateReqVO.getId());
        WeekMenuDO updateObj = buildWeekMenuDO(updateReqVO);
        updateObj.setId(updateReqVO.getId());
        weekMenuMapper.updateById(updateObj);
    }

    @Override
    public Long saveWeekMenu(WeekMenuSaveReqVO saveReqVO) {
        merchantService.validateMerchantExists(saveReqVO.getMerchantId());
        WeekMenuDO existing = weekMenuMapper.selectByMerchantAndDay(saveReqVO.getMerchantId(), saveReqVO.getDayOfWeek());
        if (existing != null) {
            saveReqVO.setId(existing.getId());
            updateWeekMenu(saveReqVO);
            return existing.getId();
        }
        return createWeekMenu(saveReqVO);
    }

    @Override
    public void deleteWeekMenu(Long id) {
        validateExists(id);
        weekMenuMapper.deleteById(id);
    }

    @Override
    public WeekMenuDO getWeekMenu(Long id) {
        WeekMenuDO weekMenu = weekMenuMapper.selectById(id);
        if (weekMenu == null) {
            throw exception(WEEK_MENU_NOT_EXISTS);
        }
        return weekMenu;
    }

    @Override
    public WeekMenuRespVO getWeekMenuResp(Long id) {
        WeekMenuRespVO respVO = BeanUtils.toBean(getWeekMenu(id), WeekMenuRespVO.class);
        fillDishIds(respVO);
        return respVO;
    }

    @Override
    public PageResult<WeekMenuDO> getWeekMenuPage(WeekMenuPageReqVO pageReqVO) {
        return weekMenuMapper.selectPage(pageReqVO);
    }

    @Override
    public List<WeekMenuRespVO> getWeekMenuRespListByMerchantId(Long merchantId) {
        List<WeekMenuDO> list = weekMenuMapper.selectAdminListByMerchantId(merchantId);
        return BeanUtils.toBean(list, WeekMenuRespVO.class, this::fillDishIds);
    }

    @Override
    public void updateWeekMenuStatus(Long id, Integer status) {
        validateExists(id);
        WeekMenuDO updateObj = new WeekMenuDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        weekMenuMapper.updateById(updateObj);
    }

    @Override
    public void fillDishIds(WeekMenuRespVO respVO) {
        if (respVO == null) {
            return;
        }
        respVO.setDishIds(extractDishIds(respVO.getMenuList()));
    }

    private WeekMenuDO buildWeekMenuDO(WeekMenuSaveReqVO reqVO) {
        WeekMenuDO weekMenu = new WeekMenuDO();
        weekMenu.setMerchantId(reqVO.getMerchantId());
        weekMenu.setDayOfWeek(reqVO.getDayOfWeek());
        weekMenu.setMenuList(convertDishIdsToMenuList(reqVO.getDishIds()));
        weekMenu.setStatus(reqVO.getStatus() != null ? reqVO.getStatus() : 1);
        return weekMenu;
    }

    private void validateExists(Long id) {
        if (weekMenuMapper.selectById(id) == null) {
            throw exception(WEEK_MENU_NOT_EXISTS);
        }
    }

    private void validateDayNotExists(Long merchantId, Integer dayOfWeek, Long excludeId) {
        WeekMenuDO existing = weekMenuMapper.selectByMerchantAndDay(merchantId, dayOfWeek);
        if (existing != null && !existing.getId().equals(excludeId)) {
            throw exception(WEEK_MENU_DAY_EXISTS);
        }
    }

    static List<Map<String, Object>> convertDishIdsToMenuList(List<Long> dishIds) {
        if (CollUtil.isEmpty(dishIds)) {
            return new ArrayList<>();
        }
        return dishIds.stream().map(dishId -> {
            Map<String, Object> item = new HashMap<>();
            item.put("dishId", dishId);
            return item;
        }).collect(Collectors.toList());
    }

    static List<Long> extractDishIds(List<Map<String, Object>> menuList) {
        if (CollUtil.isEmpty(menuList)) {
            return new ArrayList<>();
        }
        List<Long> dishIds = new ArrayList<>();
        for (Map<String, Object> item : menuList) {
            if (item == null) {
                continue;
            }
            Object dishId = item.get("dishId");
            if (dishId == null) {
                dishId = item.get("id");
            }
            if (dishId instanceof Number) {
                dishIds.add(((Number) dishId).longValue());
            }
        }
        return dishIds;
    }

}
