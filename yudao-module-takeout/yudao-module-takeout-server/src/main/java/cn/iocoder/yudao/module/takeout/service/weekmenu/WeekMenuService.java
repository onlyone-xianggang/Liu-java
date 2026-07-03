package cn.iocoder.yudao.module.takeout.service.weekmenu;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.takeout.controller.admin.weekmenu.vo.WeekMenuPageReqVO;
import cn.iocoder.yudao.module.takeout.controller.admin.weekmenu.vo.WeekMenuRespVO;
import cn.iocoder.yudao.module.takeout.controller.admin.weekmenu.vo.WeekMenuSaveReqVO;
import cn.iocoder.yudao.module.takeout.dal.dataobject.weekmenu.WeekMenuDO;
import jakarta.validation.Valid;

import java.util.List;

public interface WeekMenuService {

    List<WeekMenuDO> getWeekMenuListByMerchantId(Long merchantId);

    Long createWeekMenu(@Valid WeekMenuSaveReqVO createReqVO);

    void updateWeekMenu(@Valid WeekMenuSaveReqVO updateReqVO);

    Long saveWeekMenu(@Valid WeekMenuSaveReqVO saveReqVO);

    void deleteWeekMenu(Long id);

    WeekMenuDO getWeekMenu(Long id);

    WeekMenuRespVO getWeekMenuResp(Long id);

    PageResult<WeekMenuDO> getWeekMenuPage(WeekMenuPageReqVO pageReqVO);

    List<WeekMenuRespVO> getWeekMenuRespListByMerchantId(Long merchantId);

    void updateWeekMenuStatus(Long id, Integer status);

    void fillDishIds(WeekMenuRespVO respVO);

}
